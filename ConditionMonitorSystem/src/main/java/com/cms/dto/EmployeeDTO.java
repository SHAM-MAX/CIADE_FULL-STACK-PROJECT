package com.cms.dto;

public class EmployeeDTO {

    private Long id;
    private String username;
    private String name;
    private String email;
    private String bio;
    private String role;
    private Long companyId;
    private String companyName;
    private java.util.Set<Long> machineIds;

    public EmployeeDTO(Long id, String username, String role) {
        this(id, username, null, null, null, role);
    }

    public EmployeeDTO(Long id, String username, String name, String email, String bio, String role) {
        this.id = id;
        this.username = username;
        this.name = name;
        this.email = email;
        this.bio = bio;
        this.role = role;
    }

    public EmployeeDTO(Long id, String username, String name, String email, String bio, String role, Long companyId, String companyName) {
        this(id, username, name, email, bio, role);
        this.companyId = companyId;
        this.companyName = companyName;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getBio() {
        return bio;
    }

    public String getRole() {
        return role;
    }

    public Long getCompanyId() {
        return companyId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public java.util.Set<Long> getMachineIds() {
        return machineIds;
    }

    public void setMachineIds(java.util.Set<Long> machineIds) {
        this.machineIds = machineIds;
    }
}

