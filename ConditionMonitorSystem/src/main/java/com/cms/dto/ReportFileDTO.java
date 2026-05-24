package com.cms.dto;

public class ReportFileDTO {

    private String filename;
    private String date;

    public ReportFileDTO(String filename, String date) {
        this.filename = filename;
        this.date = date;
    }

    public String getFilename() {
        return filename;
    }

    public String getDate() {
        return date;
    }
}

