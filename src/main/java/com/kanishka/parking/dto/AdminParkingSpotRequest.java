package com.kanishka.parking.dto;

import com.kanishka.parking.model.SpotStatus;
import com.kanishka.parking.model.VehicleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AdminParkingSpotRequest {
    @NotBlank(message = "Spot number is required")
    @Size(max = 20, message = "Spot number cannot exceed 20 characters")
    private String spotNumber;

    @NotNull(message = "Vehicle type is required")
    private VehicleType type;

    @NotNull(message = "Spot status is required")
    private SpotStatus status;
}
