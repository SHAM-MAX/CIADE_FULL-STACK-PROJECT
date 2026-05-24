package com.cms.dto;

import com.cms.model.MachineStatus;

public class MachineAnalyticsResponse {
    private Long machineId;
    private String machineCode;
    private MachineStatus status;
    private double healthScore;
    private double averageTemperature;
    private double averageVibration;
    private double averageRpm;
    private long openAlerts;

    public Long getMachineId() { return machineId; }
    public void setMachineId(Long machineId) { this.machineId = machineId; }
    public String getMachineCode() { return machineCode; }
    public void setMachineCode(String machineCode) { this.machineCode = machineCode; }
    public MachineStatus getStatus() { return status; }
    public void setStatus(MachineStatus status) { this.status = status; }
    public double getHealthScore() { return healthScore; }
    public void setHealthScore(double healthScore) { this.healthScore = healthScore; }
    public double getAverageTemperature() { return averageTemperature; }
    public void setAverageTemperature(double averageTemperature) { this.averageTemperature = averageTemperature; }
    public double getAverageVibration() { return averageVibration; }
    public void setAverageVibration(double averageVibration) { this.averageVibration = averageVibration; }
    public double getAverageRpm() { return averageRpm; }
    public void setAverageRpm(double averageRpm) { this.averageRpm = averageRpm; }
    public long getOpenAlerts() { return openAlerts; }
    public void setOpenAlerts(long openAlerts) { this.openAlerts = openAlerts; }
}
