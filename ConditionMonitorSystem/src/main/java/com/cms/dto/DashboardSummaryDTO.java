package com.cms.dto;

public class DashboardSummaryDTO {

    private long totalMachines;
    private long optimalMachines;
    private long warningMachines;
    private long failureMachines;

    // ✅ REQUIRED CONSTRUCTOR (THIS FIXES YOUR ERROR)
    public DashboardSummaryDTO(
            long totalMachines,
            long optimalMachines,
            long warningMachines,
            long failureMachines
    ) {
        this.totalMachines = totalMachines;
        this.optimalMachines = optimalMachines;
        this.warningMachines = warningMachines;
        this.failureMachines = failureMachines;
    }

    public long getTotalMachines() {
        return totalMachines;
    }

    public long getOptimalMachines() {
        return optimalMachines;
    }

    public long getWarningMachines() {
        return warningMachines;
    }

    public long getFailureMachines() {
        return failureMachines;
    }
}

