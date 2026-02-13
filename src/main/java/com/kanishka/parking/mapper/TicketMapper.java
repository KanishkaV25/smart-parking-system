package com.kanishka.parking.mapper;

import com.kanishka.parking.dto.TicketResponseDTO;
import com.kanishka.parking.model.Ticket;
import org.springframework.stereotype.Component;

@Component
public class TicketMapper {

    public TicketResponseDTO toDTO(Ticket ticket) {
        return TicketResponseDTO.builder()
                .ticketId(ticket.getId())
                .spotNumber(ticket.getSpot().getSpotNumber())
                .licensePlate(ticket.getVehicle().getLicensePlate())
                .vehicleType(ticket.getVehicle().getType())
                .entryTime(ticket.getEntryTime())
                .exitTime(ticket.getExitTime())
                .fee(ticket.getFee())
                .status(ticket.isActive() ? "ACTIVE" : "COMPLETED")
                .build();
    }
}
