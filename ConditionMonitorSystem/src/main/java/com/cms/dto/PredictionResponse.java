package com.cms.dto;

import com.cms.model.MachineStatus;
import java.time.LocalDateTime;

public class PredictionResponse {
    private Long id;
    private Long machineId;
    private MachineStatus predictedStatus;
    private Double confidence;
    private LocalDateTime predictedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getMachineId() { return machineId; }
    public void setMachineId(Long machineId) { this.machineId = machineId; }
    public MachineStatus getPredictedStatus() { return predictedStatus; }
    public void setPredictedStatus(MachineStatus predictedStatus) { this.predictedStatus = predictedStatus; }
    public Double getConfidence() { return confidence; }
    public void setConfidence(Double confidence) { this.confidence = confidence; }
    public LocalDateTime getPredictedAt() { return predictedAt; }
    public void setPredictedAt(LocalDateTime predictedAt) { this.predictedAt = predictedAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
