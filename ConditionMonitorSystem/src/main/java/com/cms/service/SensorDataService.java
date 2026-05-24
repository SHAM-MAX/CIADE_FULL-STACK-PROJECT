package com.cms.service;

import com.cms.dto.SensorDataDTO;
import com.cms.dto.SensorUploadResponse;
import com.cms.exception.CsvUploadException;
import com.cms.exception.ResourceNotFoundException;
import com.cms.model.AuditLog;
import com.cms.model.Machine;
import com.cms.model.MachineStatus;
import com.cms.model.SensorData;
import com.cms.repository.AuditLogRepository;
import com.cms.repository.MachineRepository;
import com.cms.repository.SensorDataRepository;
import com.cms.security.CurrentUserService;
import com.cms.model.User;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class SensorDataService {

    private static final Logger log = LoggerFactory.getLogger(SensorDataService.class);
    private static final long MAX_UPLOAD_BYTES = 5 * 1024 * 1024;

    private final SensorDataRepository sensorDataRepository;
    private final MachineRepository machineRepository;
    private final AuditLogRepository auditLogRepository;
    private final CurrentUserService currentUserService;

    public SensorDataService(
            SensorDataRepository sensorDataRepository,
            MachineRepository machineRepository,
            AuditLogRepository auditLogRepository,
            CurrentUserService currentUserService
    ) {
        this.sensorDataRepository = sensorDataRepository;
        this.machineRepository = machineRepository;
        this.auditLogRepository = auditLogRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public void processSensorData(SensorDataDTO dto) {
        Machine machine = machineRepository.findById(dto.getMachineId())
                .orElseThrow(() -> new ResourceNotFoundException("Machine not found"));
        currentUserService.assertMachineAccess(currentUserService.currentUser(), machine);

        SensorData data = new SensorData();
        data.setMachine(machine);
        data.setTemperature(dto.getTemperature());
        data.setVibration(dto.getVibration());
        data.setRpm(dto.getRpm());

        sensorDataRepository.save(data);
        updateMachineStatus(machine, data);
    }

    @Transactional
    public SensorUploadResponse uploadCsv(MultipartFile file, String username) {
        validateUpload(file, username);
        List<RowPayload> rows = parseCsv(file, username);

        for (RowPayload row : rows) {
            SensorData data = new SensorData();
            data.setMachine(row.machine());
            data.setTemperature(row.temperature());
            data.setVibration(row.vibration());
            data.setRpm(row.rpm());
            data.setRecordedAt(row.recordedAt());

            sensorDataRepository.save(data);
            updateMachineStatus(row.machine(), data);
        }

        AuditLog auditLog = new AuditLog();
        auditLog.setAction("SENSOR_DATA_UPLOAD");
        auditLog.setUsername(username);
        auditLog.setCompany(currentUserService.currentUser().getCompany());
        auditLog.setDetails(truncate("Uploaded " + rows.size() + " sensor data records from " + file.getOriginalFilename()));
        auditLog.setTimestamp(LocalDateTime.now());
        auditLogRepository.save(auditLog);

        return new SensorUploadResponse(rows.size());
    }

    private void validateUpload(MultipartFile file, String username) {
        if (file == null || file.isEmpty()) {
            log.warn("Sensor data upload failed username={} reason=empty_file", username);
            throw new IllegalArgumentException("CSV file is required");
        }
        if (file.getSize() > MAX_UPLOAD_BYTES) {
            log.warn("Sensor data upload failed username={} reason=file_too_large size={}", username, file.getSize());
            throw new IllegalArgumentException("CSV file must be 5MB or smaller");
        }

        String filename = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase();
        boolean csvFilename = filename.endsWith(".csv");
        boolean csvContentType = contentType.equals("text/csv")
                || contentType.equals("text/plain")
                || contentType.equals("application/vnd.ms-excel");

        if (!csvFilename && !csvContentType) {
            log.warn(
                    "Sensor data upload failed username={} reason=invalid_type filename={} contentType={}",
                    username,
                    file.getOriginalFilename(),
                    file.getContentType()
            );
            throw new IllegalArgumentException("Only CSV uploads are supported");
        }
    }

    private List<RowPayload> parseCsv(MultipartFile file, String username) {
        List<RowPayload> rows = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String headerLine = reader.readLine();
            if (headerLine == null || headerLine.isBlank()) {
                throw new IllegalArgumentException("CSV header row is required");
            }

            Map<String, Integer> header = headerIndex(parseCsvLine(headerLine));
            requireColumn(header, "temperature");
            requireColumn(header, "vibration");
            requireColumn(header, "rpm");
            if (!header.containsKey("machineid") && !header.containsKey("machinecode")) {
                throw new IllegalArgumentException("CSV column machineId or machineCode is required");
            }

            String line;
            int rowNumber = 1;
            while ((line = reader.readLine()) != null) {
                rowNumber++;
                if (line.isBlank()) {
                    continue;
                }
                try {
                    rows.add(parseRow(parseCsvLine(line), header));
                } catch (IllegalArgumentException ex) {
                    errors.add("Row " + rowNumber + ": " + ex.getMessage());
                }
            }
        } catch (IOException ex) {
            log.warn("Sensor data upload failed username={} reason=read_error", username, ex);
            throw new IllegalArgumentException("CSV file could not be read");
        } catch (RuntimeException ex) {
            log.warn("Sensor data upload failed username={} reason={}", username, ex.getMessage());
            throw ex;
        }

        if (!errors.isEmpty()) {
            log.warn("Sensor data upload failed username={} invalidRows={}", username, errors.size());
            throw new CsvUploadException("CSV upload validation failed", errors);
        }
        if (rows.isEmpty()) {
            throw new IllegalArgumentException("CSV must contain at least one data row");
        }

        return rows;
    }

    private RowPayload parseRow(List<String> columns, Map<String, Integer> header) {
        Machine machine = resolveMachine(columns, header);
        Double temperature = parseDouble(value(columns, header, "temperature"), "temperature");
        Double vibration = parseDouble(value(columns, header, "vibration"), "vibration");
        Integer rpm = parseInteger(value(columns, header, "rpm"), "rpm");
        LocalDateTime recordedAt = parseRecordedAt(columns, header);

        validateSensorValues(temperature, vibration, rpm);

        return new RowPayload(machine, temperature, vibration, rpm, recordedAt);
    }

    private Machine resolveMachine(List<String> columns, Map<String, Integer> header) {
        User user = currentUserService.currentUser();
        if (header.containsKey("machineid")) {
            Long machineId = parseLong(value(columns, header, "machineid"), "machineId");
            Machine machine = machineRepository.findById(machineId)
                    .orElseThrow(() -> new IllegalArgumentException("machineId " + machineId + " does not exist"));
            currentUserService.assertMachineAccess(user, machine);
            return machine;
        }

        String machineCode = required(value(columns, header, "machinecode"), "machineCode");
        Machine machine = machineRepository.findByCode(machineCode)
                .orElseThrow(() -> new IllegalArgumentException("machineCode " + machineCode + " does not exist"));
        currentUserService.assertMachineAccess(user, machine);
        return machine;
    }

    private LocalDateTime parseRecordedAt(List<String> columns, Map<String, Integer> header) {
        if (!header.containsKey("recordedat")) {
            return null;
        }

        String rawRecordedAt = value(columns, header, "recordedat");
        if (rawRecordedAt == null || rawRecordedAt.isBlank()) {
            return null;
        }

        try {
            return LocalDateTime.parse(rawRecordedAt.trim());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("recordedAt must be ISO-8601 date-time");
        }
    }

    private void validateSensorValues(Double temperature, Double vibration, Integer rpm) {
        if (temperature < 0 || temperature > 200) {
            throw new IllegalArgumentException("temperature must be between 0 and 200");
        }
        if (vibration < 0 || vibration > 20) {
            throw new IllegalArgumentException("vibration must be between 0 and 20");
        }
        if (rpm < 0 || rpm > 10000) {
            throw new IllegalArgumentException("rpm must be between 0 and 10000");
        }
    }

    private Map<String, Integer> headerIndex(List<String> columns) {
        Map<String, Integer> header = new HashMap<>();
        for (int i = 0; i < columns.size(); i++) {
            header.put(normalizeHeader(columns.get(i)), i);
        }
        return header;
    }

    private void requireColumn(Map<String, Integer> header, String column) {
        if (!header.containsKey(normalizeHeader(column))) {
            throw new IllegalArgumentException("CSV column " + column + " is required");
        }
    }

    private String value(List<String> columns, Map<String, Integer> header, String name) {
        Integer index = header.get(normalizeHeader(name));
        if (index == null) {
            return "";
        }
        return index < columns.size() ? columns.get(index).trim() : "";
    }

    private Long parseLong(String value, String field) {
        try {
            return Long.parseLong(required(value, field));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(field + " must be a number");
        }
    }

    private Double parseDouble(String value, String field) {
        try {
            return Double.parseDouble(required(value, field));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(field + " must be a number");
        }
    }

    private Integer parseInteger(String value, String field) {
        try {
            return Integer.parseInt(required(value, field));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(field + " must be a whole number");
        }
    }

    private String required(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
        return value.trim();
    }

    private String normalizeHeader(String value) {
        return value == null ? "" : value.replace("_", "").replace("-", "").trim().toLowerCase();
    }

    private String truncate(String value) {
        if (value == null || value.length() <= 255) {
            return value;
        }
        return value.substring(0, 255);
    }

    private List<String> parseCsvLine(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean quoted = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (c == ',' && !quoted) {
                values.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }

        if (quoted) {
            throw new IllegalArgumentException("CSV row has an unclosed quoted value");
        }
        values.add(current.toString());
        return values;
    }

    private void updateMachineStatus(Machine machine, SensorData data) {
        MachineStatus status = evaluateStatus(machine, data);
        if (machine.getStatus() != status) {
            machine.setStatus(status);
        } else {
            machine.touch();
        }

        machineRepository.save(machine);
    }

    private MachineStatus evaluateStatus(Machine machine, SensorData data) {
        boolean failure =
                data.getTemperature() > machine.getTemperatureLimit()
                || data.getVibration() > machine.getVibrationLimit()
                || data.getRpm() > machine.getRpmRated();

        if (failure) {
            return MachineStatus.FAILURE;
        }

        boolean warning =
                data.getTemperature() > machine.getTemperatureLimit() * 0.85
                || data.getVibration() > machine.getVibrationLimit() * 0.85
                || data.getRpm() > machine.getRpmRated() * 0.90;

        if (warning) {
            return MachineStatus.WARNING;
        }

        return MachineStatus.OPTIMAL;
    }

    private record RowPayload(
            Machine machine,
            Double temperature,
            Double vibration,
            Integer rpm,
            LocalDateTime recordedAt
    ) {
    }
}
