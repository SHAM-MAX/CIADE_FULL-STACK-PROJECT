package com.cms.dto;

import jakarta.validation.constraints.NotNull;

public class PredictionRequest {
    @NotNull
    private Long machineId;

    public Long getMachineId() { return machineId; }
    public void setMachineId(Long machineId) { this.machineId = machineId; }
}
