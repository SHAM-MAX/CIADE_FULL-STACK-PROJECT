package com.cms.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "machines", schema = "monitoring")
public class Machine extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String code;

    @Column(nullable = false)
    private String name;

    private String location;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(name = "rpm_rated", nullable = false)
    private Integer rpmRated;

    @Column(name = "temperature_limit", nullable = false)
    private Double temperatureLimit;

    @Column(name = "vibration_limit", nullable = false)
    private Double vibrationLimit;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MachineStatus status;

    /**
     * When the CURRENT status started
     */
    @Column(name = "status_since", nullable = false)
    private LocalDateTime statusSince;

    /**
     * Last time machine was updated (sensor, admin, system)
     */
    @Column(name = "last_updated", nullable = false)
    private LocalDateTime lastUpdated;

    // =====================================================
    // ENTITY LIFECYCLE SAFETY (NON-NEGOTIABLE)
    // =====================================================

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();

        if (status == null) {
            status = MachineStatus.OPTIMAL;
        }
        statusSince = now;
        lastUpdated = now;
    }

    @PreUpdate
    protected void onUpdate() {
        lastUpdated = LocalDateTime.now();
    }

    // =====================================================
    // DOMAIN LOGIC (ONLY VALID WAY TO CHANGE STATE)
    // =====================================================

    /**
     * Change machine status.
     * Automatically updates statusSince and lastUpdated.
     */
    public void setStatus(MachineStatus newStatus) {
        if (newStatus == null) {
            throw new IllegalArgumentException("MachineStatus cannot be null");
        }

        if (this.status != newStatus) {
            this.status = newStatus;
            this.statusSince = LocalDateTime.now();
        }

        // Always touch machine when status is evaluated
        this.lastUpdated = LocalDateTime.now();
    }

    /**
     * Call this when machine is updated but status stays same.
     */
    public void touch() {
        this.lastUpdated = LocalDateTime.now();
    }

    // =====================================================
    // GETTERS
    // =====================================================

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public String getLocation() { return location; }
    public Company getCompany() { return company; }
    public Integer getRpmRated() { return rpmRated; }
    public Double getTemperatureLimit() { return temperatureLimit; }
    public Double getVibrationLimit() { return vibrationLimit; }
    public MachineStatus getStatus() { return status; }
    public LocalDateTime getStatusSince() { return statusSince; }
    public LocalDateTime getLastUpdated() { return lastUpdated; }

    // =====================================================
    // SETTERS (NON-DANGEROUS ONLY)
    // =====================================================

    public void setCode(String code) { this.code = code; }
    public void setName(String name) { this.name = name; }
    public void setLocation(String location) { this.location = location; }
    public void setCompany(Company company) { this.company = company; }
    public void setRpmRated(Integer rpmRated) { this.rpmRated = rpmRated; }
    public void setTemperatureLimit(Double temperatureLimit) { this.temperatureLimit = temperatureLimit; }
    public void setVibrationLimit(Double vibrationLimit) { this.vibrationLimit = vibrationLimit; }
}

