package com.kanishka.parking.mapper;

import com.kanishka.parking.dto.PricingBreakdownDTO;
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
                .pricingBreakdown(toPricingBreakdown(ticket))
                .status(ticket.isActive() ? "ACTIVE" : "COMPLETED")
                .build();
    }

    private PricingBreakdownDTO toPricingBreakdown(Ticket ticket) {
        if (ticket.getFee() == null && ticket.getHourlyRate() == null) {
            return null;
        }

        return PricingBreakdownDTO.builder()
                .hourlyRate(ticket.getHourlyRate())
                .gracePeriodMinutes(ticket.getGracePeriodMinutes())
                .gracePeriodApplied(Boolean.TRUE.equals(ticket.getGracePeriodApplied()))
                .totalMinutes(ticket.getTotalMinutes())
                .billableHours(ticket.getBillableHours())
                .baseAmount(ticket.getBaseAmount())
                .peakHours(ticket.getPeakHours())
                .peakMultiplier(ticket.getPeakMultiplier())
                .peakSurcharge(ticket.getPeakSurcharge())
                .subtotal(ticket.getSubtotal())
                .dailyMaxCharge(ticket.getDailyMaxCharge())
                .dailyMaxApplied(Boolean.TRUE.equals(ticket.getDailyMaxApplied()))
                .lostTicketApplied(Boolean.TRUE.equals(ticket.getLostTicketApplied()))
                .lostTicketFee(ticket.getLostTicketFee())
                .finalAmount(ticket.getFee())
                .build();
    }
}
