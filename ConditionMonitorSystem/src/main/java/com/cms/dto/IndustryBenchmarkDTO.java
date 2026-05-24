package com.cms.dto;

public class IndustryBenchmarkDTO {

    private double avgTemperature;
    private double avgVibration;
    private double industryTemperature;
    private double industryVibration;
    private String status;

    public IndustryBenchmarkDTO(
            double avgTemperature,
            double avgVibration,
            double industryTemperature,
            double industryVibration,
            String status
    ) {
        this.avgTemperature = avgTemperature;
        this.avgVibration = avgVibration;
        this.industryTemperature = industryTemperature;
        this.industryVibration = industryVibration;
        this.status = status;
    }

    public double getAvgTemperature() {
        return avgTemperature;
    }

    public double getAvgVibration() {
        return avgVibration;
    }

    public double getIndustryTemperature() {
        return industryTemperature;
    }

    public double getIndustryVibration() {
        return industryVibration;
    }

    public String getStatus() {
        return status;
    }
}

