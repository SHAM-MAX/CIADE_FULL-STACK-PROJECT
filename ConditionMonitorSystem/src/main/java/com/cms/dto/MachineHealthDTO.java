package com.cms.dto;

import java.sql.Timestamp;

public class MachineHealthDTO {

    private Long machineId;
    private String machineName;
    private String status;
    private Double probability;
    private Timestamp readingTime;

    public MachineHealthDTO(
            Long machineId,
            String machineName,
            String status,
            Double probability,
            Timestamp readingTime
    ) {
        this.machineId = machineId;
        this.machineName = machineName;
        this.status = status;
        this.probability = probability;
        this.readingTime = readingTime;
    }

    public Long getMachineId() {
        return machineId;
    }

    public String getMachineName() {
        return machineName;
    }

    public String getStatus() {
        return status;
    }

    public Double getProbability() {
        return probability;
    }

    public Timestamp getReadingTime() {
        return readingTime;
    }
}

