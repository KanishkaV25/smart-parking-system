package com.kanishka.parking.service;

import com.kanishka.parking.dto.ReservationRequest;
import com.kanishka.parking.dto.ReservationResponseDTO;
import com.kanishka.parking.dto.TicketResponseDTO;
import com.kanishka.parking.event.ParkingEvent;
import com.kanishka.parking.exception.BadRequestException;
import com.kanishka.parking.exception.ParkingLotFullException;
import com.kanishka.parking.exception.ResourceNotFoundException;
import com.kanishka.parking.mapper.TicketMapper;
import com.kanishka.parking.model.ParkingSpot;
import com.kanishka.parking.model.Reservation;
import com.kanishka.parking.model.ReservationStatus;
import com.kanishka.parking.model.SpotStatus;
import com.kanishka.parking.model.Ticket;
import com.kanishka.parking.model.User;
import com.kanishka.parking.model.Vehicle;
import com.kanishka.parking.repository.ParkingSpotRepository;
import com.kanishka.parking.repository.ReservationRepository;
import com.kanishka.parking.repository.TicketRepository;
import com.kanishka.parking.repository.UserRepository;
import com.kanishka.parking.repository.VehicleRepository;
import com.kanishka.parking.strategy.SpotAllocationStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private static final int CHECKIN_GRACE_MINUTES = 15;

    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final ParkingSpotRepository parkingSpotRepository;
    private final TicketRepository ticketRepository;
    private final SpotAllocationStrategy spotAllocationStrategy;
    private final TicketMapper ticketMapper;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public ReservationResponseDTO reserveSpot(ReservationRequest request, String username) {
        expireOverdueReservations();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        if (reservationRepository.existsByLicensePlateAndStatus(request.getLicensePlate(), ReservationStatus.ACTIVE)) {
            throw new BadRequestException("Vehicle already has an active reservation");
        }

        ParkingSpot spot = spotAllocationStrategy.findSpot(request.getVehicleType(), request.getReservedFrom())
                .orElseThrow(() -> new ParkingLotFullException("No reservable spot available for " + request.getVehicleType()));

        LocalDateTime expiresAt = request.getReservedFrom().plusMinutes(CHECKIN_GRACE_MINUTES);
        if (reservationRepository.existsBySpotAndStatusAndReservedFromLessThanEqualAndExpiresAtGreaterThanEqual(
                spot, ReservationStatus.ACTIVE, expiresAt, request.getReservedFrom())) {
            throw new ParkingLotFullException("Selected spot is no longer available for that reservation time");
        }

        Reservation reservation = Reservation.builder()
                .user(user)
                .spot(spot)
                .licensePlate(request.getLicensePlate())
                .vehicleType(request.getVehicleType())
                .reservedFrom(request.getReservedFrom())
                .expiresAt(expiresAt)
                .status(ReservationStatus.ACTIVE)
                .build();

        reservationRepository.save(reservation);
        eventPublisher.publishEvent(new ParkingEvent(this, "RESERVE", username,
                "Reserved spot " + spot.getSpotNumber() + " for vehicle " + request.getLicensePlate()));

        return toDTO(reservation);
    }

    @Transactional
    public ReservationResponseDTO cancelReservation(Long reservationId, String username) {
        expireOverdueReservations();
        Reservation reservation = getReservationForUser(reservationId, username);

        if (reservation.getStatus() != ReservationStatus.ACTIVE) {
            throw new BadRequestException("Only active reservations can be cancelled");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservation.setCancelledAt(LocalDateTime.now());
        reservationRepository.save(reservation);

        eventPublisher.publishEvent(new ParkingEvent(this, "CANCEL_RESERVATION", username,
                "Cancelled reservation " + reservation.getId()));

        return toDTO(reservation);
    }

    @Transactional
    public TicketResponseDTO checkInReservation(Long reservationId, String username) {
        expireOverdueReservations();
        Reservation reservation = getReservationForUser(reservationId, username);
        LocalDateTime now = LocalDateTime.now();

        if (reservation.getStatus() != ReservationStatus.ACTIVE) {
            throw new BadRequestException("Reservation is not active");
        }
        if (now.isBefore(reservation.getReservedFrom())) {
            throw new BadRequestException("Reservation check-in has not started yet");
        }
        if (now.isAfter(reservation.getExpiresAt())) {
            reservation.setStatus(ReservationStatus.EXPIRED);
            reservationRepository.save(reservation);
            throw new BadRequestException("Reservation expired because check-in was more than 15 minutes late");
        }
        if (reservation.getSpot().getStatus() != SpotStatus.AVAILABLE) {
            throw new ParkingLotFullException("Reserved spot is not available for check-in");
        }

        Vehicle vehicle = vehicleRepository.findByLicensePlate(reservation.getLicensePlate())
                .orElseGet(() -> vehicleRepository.save(Vehicle.builder()
                        .licensePlate(reservation.getLicensePlate())
                        .type(reservation.getVehicleType())
                        .build()));

        ParkingSpot spot = reservation.getSpot();
        spot.setStatus(SpotStatus.OCCUPIED);
        parkingSpotRepository.save(spot);

        Ticket ticket = Ticket.builder()
                .vehicle(vehicle)
                .spot(spot)
                .entryTime(now)
                .active(true)
                .build();
        ticketRepository.save(ticket);

        reservation.setTicket(ticket);
        reservation.setCheckedInAt(now);
        reservation.setStatus(ReservationStatus.CHECKED_IN);
        reservationRepository.save(reservation);

        eventPublisher.publishEvent(new ParkingEvent(this, "RESERVATION_CHECKIN", username,
                "Reservation " + reservation.getId() + " checked in at " + spot.getSpotNumber()));

        return ticketMapper.toDTO(ticket);
    }

    @Transactional(readOnly = true)
    public List<ReservationResponseDTO> getMyReservations(String username) {
        return reservationRepository.findByUser_UsernameOrderByReservedFromDesc(username).stream()
                .map(this::toDTO)
                .toList();
    }

    private Reservation getReservationForUser(Long reservationId, String username) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + reservationId));

        if (!reservation.getUser().getUsername().equals(username)) {
            throw new BadRequestException("Reservation does not belong to the current user");
        }
        return reservation;
    }

    private void expireOverdueReservations() {
        reservationRepository.expireOverdueReservations(LocalDateTime.now());
    }

    private ReservationResponseDTO toDTO(Reservation reservation) {
        Long ticketId = reservation.getTicket() != null ? reservation.getTicket().getId() : null;
        return ReservationResponseDTO.builder()
                .reservationId(reservation.getId())
                .username(reservation.getUser().getUsername())
                .spotNumber(reservation.getSpot().getSpotNumber())
                .licensePlate(reservation.getLicensePlate())
                .vehicleType(reservation.getVehicleType())
                .reservedFrom(reservation.getReservedFrom())
                .expiresAt(reservation.getExpiresAt())
                .status(reservation.getStatus())
                .ticketId(ticketId)
                .build();
    }
}
