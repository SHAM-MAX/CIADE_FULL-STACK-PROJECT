package com.cms.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public class SensorDataDTO {

    @NotNull(message = "machineId is required")
    private Long machineId;

    @NotNull(message = "temperature is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "temperature cannot be negative")
    @DecimalMax(value = "200.0", inclusive = true, message = "temperature too high")
    private Double temperature;

    @NotNull(message = "vibration is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "vibration cannot be negative")
    @DecimalMax(value = "20.0", inclusive = true, message = "vibration too high")
    private Double vibration;

    @NotNull(message = "rpm is required")
    @DecimalMin(value = "0", inclusive = true, message = "rpm cannot be negative")
    @DecimalMax(value = "10000", inclusive = true, message = "rpm too high")
    private Integer rpm;

    // ================= GETTERS & SETTERS =================

    public Long getMachineId() {
        return machineId;
    }

    public void setMachineId(Long machineId) {
        this.machineId = machineId;
    }

    public Double getTemperature() {
        return temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }

    public Double getVibration() {
        return vibration;
    }

    public void setVibration(Double vibration) {
        this.vibration = vibration;
    }

    public Integer getRpm() {
        return rpm;
    }

    public void setRpm(Integer rpm) {
        this.rpm = rpm;
    }
}

