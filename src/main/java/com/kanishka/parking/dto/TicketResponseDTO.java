package com.kanishka.parking.dto;

import com.kanishka.parking.model.VehicleType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class TicketResponseDTO {
    private Long ticketId;
    private String spotNumber;
    private String licensePlate;
    private VehicleType vehicleType;
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private Double fee;
    private PricingBreakdownDTO pricingBreakdown;
    private String status;
}
