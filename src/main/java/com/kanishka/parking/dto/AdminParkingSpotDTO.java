package com.kanishka.parking.dto;

import com.kanishka.parking.model.SpotStatus;
import com.kanishka.parking.model.VehicleType;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AdminParkingSpotDTO {
    private Long id;
    private String spotNumber;
    private VehicleType type;
    private SpotStatus status;
}
