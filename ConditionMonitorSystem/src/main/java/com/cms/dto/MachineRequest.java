package com.cms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class MachineRequest {

    @NotBlank
    @Size(max = 50)
    private String code;

    @NotBlank
    @Size(max = 150)
    private String name;

    @Size(max = 150)
    private String location;

    @NotNull
    @Positive
    private Integer rpmRated;

    @NotNull
    @Positive
    private Double temperatureLimit;

    @NotNull
    @Positive
    private Double vibrationLimit;

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public Integer getRpmRated() { return rpmRated; }
    public void setRpmRated(Integer rpmRated) { this.rpmRated = rpmRated; }
    public Double getTemperatureLimit() { return temperatureLimit; }
    public void setTemperatureLimit(Double temperatureLimit) { this.temperatureLimit = temperatureLimit; }
    public Double getVibrationLimit() { return vibrationLimit; }
    public void setVibrationLimit(Double vibrationLimit) { this.vibrationLimit = vibrationLimit; }
}
