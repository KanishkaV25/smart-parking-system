package com.kanishka.parking.dto;

import com.kanishka.parking.model.ReservationStatus;
import com.kanishka.parking.model.VehicleType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ReservationResponseDTO {
    private Long reservationId;
    private String username;
    private String spotNumber;
    private String licensePlate;
    private VehicleType vehicleType;
    private LocalDateTime reservedFrom;
    private LocalDateTime expiresAt;
    private ReservationStatus status;
    private Long ticketId;
}
