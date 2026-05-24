package com.cms.dto;

import java.time.LocalDateTime;

public class PredictionDTO {

    private Long id;
    private Long machineId;
    private String status;
    private Double probability;
    private LocalDateTime readingTime;

    public PredictionDTO() {
    }

    public PredictionDTO(
            Long id,
            Long machineId,
            String status,
            Double probability,
            LocalDateTime readingTime
    ) {
        this.id = id;
        this.machineId = machineId;
        this.status = status;
        this.probability = probability;
        this.readingTime = readingTime;
    }

    public Long getId() {
        return id;
    }

    public Long getMachineId() {
        return machineId;
    }

    public String getStatus() {
        return status;
    }

    public Double getProbability() {
        return probability;
    }

    public LocalDateTime getReadingTime() {
        return readingTime;
    }
}

