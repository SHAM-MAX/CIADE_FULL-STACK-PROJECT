package com.cms.dto;

import com.cms.model.MachineStatus;
import java.time.LocalDateTime;

public class MachineDTO {

    private Long id;
    private String code;
    private String name;
    private String location;
    private Integer rpmRated;
    private Double temperatureLimit;
    private Double vibrationLimit;
    private MachineStatus status;
    private LocalDateTime statusSince;
    private LocalDateTime lastUpdated;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long companyId;
    private String companyName;

    // ========= GETTERS & SETTERS =========

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Integer getRpmRated() {
        return rpmRated;
    }

    public void setRpmRated(Integer rpmRated) {
        this.rpmRated = rpmRated;
    }

    public Double getTemperatureLimit() {
        return temperatureLimit;
    }

    public void setTemperatureLimit(Double temperatureLimit) {
        this.temperatureLimit = temperatureLimit;
    }

    public Double getVibrationLimit() {
        return vibrationLimit;
    }

    public void setVibrationLimit(Double vibrationLimit) {
        this.vibrationLimit = vibrationLimit;
    }

    public MachineStatus getStatus() {
        return status;
    }

    public void setStatus(MachineStatus status) {
        this.status = status;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public LocalDateTime getStatusSince() {
        return statusSince;
    }

    public void setStatusSince(LocalDateTime statusSince) {
        this.statusSince = statusSince;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Long getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Long companyId) {
        this.companyId = companyId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }
}

