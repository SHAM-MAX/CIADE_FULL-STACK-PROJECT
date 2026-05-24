package com.cms.dto;

import jakarta.validation.constraints.NotNull;
import java.util.Set;

public class MachineAccessRequest {

    @NotNull
    private Set<Long> machineIds;

    public Set<Long> getMachineIds() {
        return machineIds;
    }

    public void setMachineIds(Set<Long> machineIds) {
        this.machineIds = machineIds;
    }
}
