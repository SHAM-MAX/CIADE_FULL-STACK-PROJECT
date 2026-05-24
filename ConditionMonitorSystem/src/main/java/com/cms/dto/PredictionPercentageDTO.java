package com.cms.dto;

public class PredictionPercentageDTO {

    private String status;
    private double percentage;

    public PredictionPercentageDTO(String status, double percentage) {
        this.status = status;
        this.percentage = percentage;
    }

    public String getStatus() {
        return status;
    }

    public double getPercentage() {
        return percentage;
    }
}

