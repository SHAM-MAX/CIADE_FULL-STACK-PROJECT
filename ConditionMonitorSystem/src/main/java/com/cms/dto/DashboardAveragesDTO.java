package com.cms.dto;

public class DashboardAveragesDTO {

    private double avgTemperature;
    private double avgVibration;

    public DashboardAveragesDTO(double avgTemperature, double avgVibration) {
        this.avgTemperature = avgTemperature;
        this.avgVibration = avgVibration;
    }

    public double getAvgTemperature() {
        return avgTemperature;
    }

    public double getAvgVibration() {
        return avgVibration;
    }
}

