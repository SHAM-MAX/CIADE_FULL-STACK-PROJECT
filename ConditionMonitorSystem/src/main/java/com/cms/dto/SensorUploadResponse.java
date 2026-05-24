package com.cms.dto;

public class SensorUploadResponse {

    private int recordsProcessed;

    public SensorUploadResponse(int recordsProcessed) {
        this.recordsProcessed = recordsProcessed;
    }

    public int getRecordsProcessed() {
        return recordsProcessed;
    }
}
