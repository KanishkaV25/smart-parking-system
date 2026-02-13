package com.kanishka.parking.service;

import com.kanishka.parking.dto.DashboardStatsDTO;
import com.kanishka.parking.dto.ParkingRequest;
import com.kanishka.parking.dto.TicketResponseDTO;
import com.kanishka.parking.event.ParkingEvent;
import com.kanishka.parking.exception.ParkingLotFullException;
import com.kanishka.parking.mapper.DashboardMapper;
import com.kanishka.parking.mapper.TicketMapper;
import com.kanishka.parking.model.*;
import com.kanishka.parking.repository.*;
import com.kanishka.parking.strategy.SpotAllocationStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ParkingService {

    private final ParkingSpotRepository parkingSpotRepository;
    private final VehicleRepository vehicleRepository;
    private final TicketRepository ticketRepository;
    private final SpotAllocationStrategy spotAllocationStrategy;
    private final TicketMapper ticketMapper;
    private final DashboardMapper dashboardMapper;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public TicketResponseDTO parkVehicle(ParkingRequest request, String username) {
        if (parkingSpotRepository.countByStatus(SpotStatus.AVAILABLE) == 0) {
            throw new ParkingLotFullException("No Parking Spots Available");
        }

        // 1. Find Spot using Strategy
        ParkingSpot spot = spotAllocationStrategy.findSpot(request.getVehicleType())
                .orElseThrow(() -> new ParkingLotFullException("No spot available for " + request.getVehicleType()));

        // 2. Find or Create Vehicle
        Vehicle vehicle = vehicleRepository.findByLicensePlate(request.getLicensePlate())
                .orElseGet(() -> vehicleRepository.save(Vehicle.builder()
                        .licensePlate(request.getLicensePlate())
                        .type(request.getVehicleType())
                        .build()));

        // 3. Mark Spot Occupied
        spot.setStatus(SpotStatus.OCCUPIED);
        parkingSpotRepository.save(spot);

        // 4. Create Ticket
        Ticket ticket = Ticket.builder()
                .vehicle(vehicle)
                .spot(spot)
                .entryTime(LocalDateTime.now())
                .active(true)
                .build();
        ticketRepository.save(ticket);

        // 5. Fire Event (Audit Log handled asynchronously)
        eventPublisher.publishEvent(new ParkingEvent(this, "PARK", username, 
            "Vehicle " + vehicle.getLicensePlate() + " parked at " + spot.getSpotNumber()));

        return ticketMapper.toDTO(ticket);
    }

    @Transactional
    public TicketResponseDTO exitVehicle(Long ticketId, String username) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new com.kanishka.parking.exception.ResourceNotFoundException("Ticket not found with id: " + ticketId));

        if (!ticket.isActive()) {
            throw new com.kanishka.parking.exception.BadRequestException("Ticket already paid/closed");
        }

        // 1. Calculate Fee
        LocalDateTime exitTime = LocalDateTime.now();
        ticket.setExitTime(exitTime);
        ticket.setFee(calculateFee(ticket.getEntryTime(), exitTime));
        ticket.setActive(false);

        // 2. Free Spot
        ParkingSpot spot = ticket.getSpot();
        spot.setStatus(SpotStatus.AVAILABLE);
        parkingSpotRepository.save(spot);
        ticketRepository.save(ticket);

        // 3. Fire Event
        eventPublisher.publishEvent(new ParkingEvent(this, "EXIT", username, 
            "Vehicle " + ticket.getVehicle().getLicensePlate() + " exited from " + spot.getSpotNumber() + ". Fee: " + ticket.getFee()));

        return ticketMapper.toDTO(ticket);
    }

    public DashboardStatsDTO getDashboardStats() {
        long totalSpots = parkingSpotRepository.count();
        long availableSpots = parkingSpotRepository.countByStatus(SpotStatus.AVAILABLE);
        long occupiedSpots = parkingSpotRepository.countByStatus(SpotStatus.OCCUPIED);
        
        // Calculate today's revenue
        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = LocalDate.now().atTime(23, 59, 59);
        Double revenue = ticketRepository.calculateRevenueBetween(start, end);
        if (revenue == null) revenue = 0.0;

        long activeTickets = ticketRepository.countByActiveTrue();

        return dashboardMapper.toDTO(totalSpots, availableSpots, occupiedSpots, revenue, activeTickets);
    }

    private Double calculateFee(LocalDateTime entry, LocalDateTime exit) {
        long minutes = Duration.between(entry, exit).toMinutes();
        if (minutes == 0) return 0.0; // Grace period
        long hours = (long) Math.ceil(minutes / 60.0);
        return hours * 10.0; // $10 per hour flat rate
    }
}
