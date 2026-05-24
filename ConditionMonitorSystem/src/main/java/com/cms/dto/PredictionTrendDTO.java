package com.cms.dto;

import java.time.LocalDateTime;

public class PredictionTrendDTO {

    private LocalDateTime predictedAt;
    private String status;
    private double confidence;

    public PredictionTrendDTO(
            LocalDateTime predictedAt,
            String status,
            double confidence
    ) {
        this.predictedAt = predictedAt;
        this.status = status;
        this.confidence = confidence;
    }

    public LocalDateTime getPredictedAt() {
        return predictedAt;
    }

    public String getStatus() {
        return status;
    }

    public double getConfidence() {
        return confidence;
    }
}

