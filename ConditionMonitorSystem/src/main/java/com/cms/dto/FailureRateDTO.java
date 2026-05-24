package com.cms.dto;

public class FailureRateDTO {

    private Long machineId;
    private String machineName;
    private long failureCount;

    public FailureRateDTO(Long machineId, String machineName, long failureCount) {
        this.machineId = machineId;
        this.machineName = machineName;
        this.failureCount = failureCount;
    }

    public Long getMachineId() {
        return machineId;
    }

    public String getMachineName() {
        return machineName;
    }

    public long getFailureCount() {
        return failureCount;
    }
}

