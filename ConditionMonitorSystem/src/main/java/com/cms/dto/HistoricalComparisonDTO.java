package com.cms.dto;

public class HistoricalComparisonDTO {

    // Last 7 days
    private double lastWeekAvgTemperature;
    private double lastWeekAvgVibration;

    // Previous 7 days
    private double previousWeekAvgTemperature;
    private double previousWeekAvgVibration;

    public HistoricalComparisonDTO(
            double lastWeekAvgTemperature,
            double lastWeekAvgVibration,
            double previousWeekAvgTemperature,
            double previousWeekAvgVibration
    ) {
        this.lastWeekAvgTemperature = lastWeekAvgTemperature;
        this.lastWeekAvgVibration = lastWeekAvgVibration;
        this.previousWeekAvgTemperature = previousWeekAvgTemperature;
        this.previousWeekAvgVibration = previousWeekAvgVibration;
    }

    public double getLastWeekAvgTemperature() {
        return lastWeekAvgTemperature;
    }

    public double getLastWeekAvgVibration() {
        return lastWeekAvgVibration;
    }

    public double getPreviousWeekAvgTemperature() {
        return previousWeekAvgTemperature;
    }

    public double getPreviousWeekAvgVibration() {
        return previousWeekAvgVibration;
    }
}

