package com.cms.dto;

public class PredictRequestDTO {

    @jakarta.validation.constraints.NotNull(message = "vibration is required")
    @jakarta.validation.constraints.DecimalMin(value = "0.0", inclusive = true, message = "vibration cannot be negative")
    @jakarta.validation.constraints.DecimalMax(value = "20.0", inclusive = true, message = "vibration too high")
    private Double vibration;

    @jakarta.validation.constraints.NotNull(message = "temp is required")
    @jakarta.validation.constraints.DecimalMin(value = "0.0", inclusive = true, message = "temp cannot be negative")
    @jakarta.validation.constraints.DecimalMax(value = "200.0", inclusive = true, message = "temp too high")
    private Double temp;

    @jakarta.validation.constraints.NotNull(message = "rpm is required")
    @jakarta.validation.constraints.Min(value = 0, message = "rpm cannot be negative")
    @jakarta.validation.constraints.Max(value = 10000, message = "rpm too high")
    private Integer rpm;

    public Double getVibration() {
        return vibration;
    }

    public void setVibration(Double vibration) {
        this.vibration = vibration;
    }

    public Double getTemp() {
        return temp;
    }

    public void setTemp(Double temp) {
        this.temp = temp;
    }

    public Integer getRpm() {
        return rpm;
    }

    public void setRpm(Integer rpm) {
        this.rpm = rpm;
    }
}

