package com.cms.controller;

import com.cms.dto.ApiResponse;
import com.cms.dto.ApiResponses;
import com.cms.dto.SensorDataDTO;
import com.cms.dto.SensorUploadResponse;
import com.cms.security.SecurityConstants;
import com.cms.service.SensorDataService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/sensor-data")
public class SensorDataController {

    private final SensorDataService sensorDataService;

    public SensorDataController(SensorDataService sensorDataService) {
        this.sensorDataService = sensorDataService;
    }

    @PostMapping
    @Operation(summary = "Accept real-time sensor data from a machine")
    public ResponseEntity<ApiResponse<Void>> saveSensorData(
            @Valid @RequestBody SensorDataDTO dto
    ) {
        sensorDataService.processSensorData(dto);
        return ApiResponses.created("Sensor data saved successfully", null);
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize(SecurityConstants.ADMIN_ONLY)
    @Operation(summary = "Upload sensor data CSV")
    public ResponseEntity<ApiResponse<SensorUploadResponse>> uploadSensorData(
            @RequestPart("file") MultipartFile file,
            Principal principal
    ) {
        String username = principal == null ? "system" : principal.getName();
        return ApiResponses.created("Sensor data uploaded successfully", sensorDataService.uploadCsv(file, username));
    }
}
