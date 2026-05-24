package com.cms.service;

import com.cms.model.AuditLog;
import com.cms.model.Machine;
import com.cms.model.MachineStatus;
import com.cms.model.SensorData;
import com.cms.repository.AuditLogRepository;
import com.cms.repository.MachineRepository;
import org.springframework.stereotype.Service;

@Service
public class SensorProcessingService {

    private final MachineRepository machineRepository;
    private final PredictionService predictionService;
    private final AuditLogRepository auditLogRepository;

    public SensorProcessingService(
            MachineRepository machineRepository,
            PredictionService predictionService,
            AuditLogRepository auditLogRepository
    ) {
        this.machineRepository = machineRepository;
        this.predictionService = predictionService;
        this.auditLogRepository = auditLogRepository;
    }

    /**
     * CORE INDUSTRIAL PIPELINE
     * SensorData → Machine Health → Prediction → Audit
     */
    public void processSensorData(SensorData data, String performedBy) {

        Machine machine = data.getMachine();

        MachineStatus previousStatus = machine.getStatus();
        MachineStatus newStatus = evaluateStatus(machine, data);

        // ✅ DOMAIN-SAFE STATUS UPDATE
        if (previousStatus == null || previousStatus != newStatus) {
            machine.setStatus(newStatus); // updates statusSince + lastUpdated internally
        } else {
            machine.touch(); // status unchanged → only update lastUpdated
        }

        machineRepository.save(machine);

        // 2️⃣ Generate prediction
        predictionService.generatePrediction(machine.getId());

        // 3️⃣ Audit log
        AuditLog log = new AuditLog();
        log.setAction("SENSOR_DATA_PROCESSED");
        log.setUsername(performedBy);
        log.setDetails(
                "Machine " + machine.getCode() +
                " | Status: " + previousStatus + " → " + newStatus +
                " | Temp=" + data.getTemperature() +
                ", Vib=" + data.getVibration() +
                ", RPM=" + data.getRpm()
        );
        log.setTimestamp(java.time.LocalDateTime.now());

        auditLogRepository.save(log);
    }

    // ================= INTERNAL RULE ENGINE =================

    private MachineStatus evaluateStatus(Machine m, SensorData d) {

        boolean critical =
                d.getTemperature() > m.getTemperatureLimit()
                || d.getVibration() > m.getVibrationLimit()
                || d.getRpm() > m.getRpmRated();

        if (critical) {
            return MachineStatus.FAILURE;
        }

        boolean warning =
                d.getTemperature() > m.getTemperatureLimit() * 0.85
                || d.getVibration() > m.getVibrationLimit() * 0.85
                || d.getRpm() > m.getRpmRated() * 0.9;

        if (warning) {
            return MachineStatus.WARNING;
        }

        return MachineStatus.OPTIMAL;
    }
}

