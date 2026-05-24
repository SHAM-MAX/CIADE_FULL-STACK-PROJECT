package com.cms.dto;

import java.time.LocalDateTime;

public class AuditLogResponse {

    private Long id;
    private String action;
    private String username;
    private String details;
    private LocalDateTime timestamp;

    public AuditLogResponse(Long id, String action, String username, String details, LocalDateTime timestamp) {
        this.id = id;
        this.action = action;
        this.username = username;
        this.details = details;
        this.timestamp = timestamp;
    }

    public Long getId() {
        return id;
    }

    public String getAction() {
        return action;
    }

    public String getUsername() {
        return username;
    }

    public String getDetails() {
        return details;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}
