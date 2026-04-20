package com.kanishka.parking.dto;

import com.kanishka.parking.model.SpotStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AdminParkingSpotStatusRequest {
    @NotNull(message = "Spot status is required")
    private SpotStatus status;
}
