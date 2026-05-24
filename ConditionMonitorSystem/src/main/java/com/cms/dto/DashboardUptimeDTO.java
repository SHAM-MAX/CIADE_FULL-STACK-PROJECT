package com.cms.dto;

public class DashboardUptimeDTO {

    private double uptimePercentage;
    private long totalMachines;
    private long failedMachines;

    public DashboardUptimeDTO(double uptimePercentage, long totalMachines, long failedMachines) {
        this.uptimePercentage = uptimePercentage;
        this.totalMachines = totalMachines;
        this.failedMachines = failedMachines;
    }

    public double getUptimePercentage() {
        return uptimePercentage;
    }

    public long getTotalMachines() {
        return totalMachines;
    }

    public long getFailedMachines() {
        return failedMachines;
    }
}

