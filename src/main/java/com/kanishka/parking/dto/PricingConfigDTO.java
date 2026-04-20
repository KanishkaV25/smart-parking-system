package com.kanishka.parking.dto;

import com.kanishka.parking.model.VehicleType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PricingConfigDTO {
    private Long id;

    @NotNull(message = "Vehicle type is required")
    private VehicleType vehicleType;

    @NotNull(message = "Hourly rate is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Hourly rate must be greater than 0")
    private Double hourlyRate;

    @NotNull(message = "Grace period is required")
    @Min(value = 0, message = "Grace period cannot be negative")
    private Integer gracePeriodMinutes;

    @NotNull(message = "Daily maximum charge is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Daily maximum charge must be greater than 0")
    private Double dailyMaxCharge;

    @NotNull(message = "Peak multiplier is required")
    @DecimalMin(value = "1.0", message = "Peak multiplier must be at least 1")
    private Double peakMultiplier;

    @NotNull(message = "Morning peak start hour is required")
    @Min(0)
    @Max(23)
    private Integer morningPeakStartHour;

    @NotNull(message = "Morning peak end hour is required")
    @Min(1)
    @Max(24)
    private Integer morningPeakEndHour;

    @NotNull(message = "Evening peak start hour is required")
    @Min(0)
    @Max(23)
    private Integer eveningPeakStartHour;

    @NotNull(message = "Evening peak end hour is required")
    @Min(1)
    @Max(24)
    private Integer eveningPeakEndHour;

    @NotNull(message = "Lost ticket fee is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Lost ticket fee must be greater than 0")
    private Double lostTicketFee;
}
