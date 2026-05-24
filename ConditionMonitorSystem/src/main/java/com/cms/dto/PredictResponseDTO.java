package com.cms.dto;

public class PredictResponseDTO {

    private String status;
    private int rule;
    private double confidence;

    // ✅ REQUIRED constructor (THIS FIXES YOUR ERROR)
    public PredictResponseDTO(String status, int rule, double confidence) {
        this.status = status;
        this.rule = rule;
        this.confidence = confidence;
    }

    // ===== Getters =====
    public String getStatus() {
        return status;
    }

    public int getRule() {
        return rule;
    }

    public double getConfidence() {
        return confidence;
    }
}

