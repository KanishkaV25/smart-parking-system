package com.kanishka.parking.service;

import com.kanishka.parking.dto.ReservationRequest;
import com.kanishka.parking.exception.BadRequestException;
import com.kanishka.parking.mapper.TicketMapper;
import com.kanishka.parking.model.ParkingSpot;
import com.kanishka.parking.model.Reservation;
import com.kanishka.parking.model.ReservationStatus;
import com.kanishka.parking.model.Role;
import com.kanishka.parking.model.SpotStatus;
import com.kanishka.parking.model.User;
import com.kanishka.parking.model.VehicleType;
import com.kanishka.parking.repository.ParkingSpotRepository;
import com.kanishka.parking.repository.ReservationRepository;
import com.kanishka.parking.repository.TicketRepository;
import com.kanishka.parking.repository.UserRepository;
import com.kanishka.parking.repository.VehicleRepository;
import com.kanishka.parking.strategy.SpotAllocationStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private ParkingSpotRepository parkingSpotRepository;

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private SpotAllocationStrategy spotAllocationStrategy;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    private ReservationService reservationService;

    @BeforeEach
    void setUp() {
        reservationService = new ReservationService(
                reservationRepository,
                userRepository,
                vehicleRepository,
                parkingSpotRepository,
                ticketRepository,
                spotAllocationStrategy,
                new TicketMapper(),
                eventPublisher
        );
    }

    @Test
    void reserveSpotCreatesActiveReservationWithFifteenMinuteExpiry() {
        LocalDateTime reservedFrom = LocalDateTime.now().plusHours(1);
        ReservationRequest request = reservationRequest("KA01AB1234", reservedFrom);
        User user = User.builder().username("operator").role(Role.OPERATOR).password("encoded").build();
        ParkingSpot spot = ParkingSpot.builder().spotNumber("A1").type(VehicleType.CAR).status(SpotStatus.AVAILABLE).build();

        when(userRepository.findByUsername("operator")).thenReturn(Optional.of(user));
        when(reservationRepository.existsByLicensePlateAndStatus("KA01AB1234", ReservationStatus.ACTIVE)).thenReturn(false);
        when(spotAllocationStrategy.findSpot(VehicleType.CAR, reservedFrom)).thenReturn(Optional.of(spot));
        when(reservationRepository.existsBySpotAndStatusAndReservedFromLessThanEqualAndExpiresAtGreaterThanEqual(
                spot, ReservationStatus.ACTIVE, reservedFrom.plusMinutes(15), reservedFrom)).thenReturn(false);
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = reservationService.reserveSpot(request, "operator");

        assertThat(response.getStatus()).isEqualTo(ReservationStatus.ACTIVE);
        assertThat(response.getExpiresAt()).isEqualTo(reservedFrom.plusMinutes(15));
        assertThat(response.getSpotNumber()).isEqualTo("A1");
        verify(reservationRepository).expireOverdueReservations(any(LocalDateTime.class));
    }

    @Test
    void checkInReservationMarksLateReservationExpired() {
        LocalDateTime reservedFrom = LocalDateTime.now().minusMinutes(30);
        User user = User.builder().username("operator").role(Role.OPERATOR).password("encoded").build();
        Reservation reservation = Reservation.builder()
                .user(user)
                .spot(ParkingSpot.builder().spotNumber("A1").type(VehicleType.CAR).status(SpotStatus.AVAILABLE).build())
                .licensePlate("KA01AB1234")
                .vehicleType(VehicleType.CAR)
                .reservedFrom(reservedFrom)
                .expiresAt(reservedFrom.plusMinutes(15))
                .status(ReservationStatus.ACTIVE)
                .build();

        when(reservationRepository.findById(10L)).thenReturn(Optional.of(reservation));

        assertThatThrownBy(() -> reservationService.checkInReservation(10L, "operator"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Reservation expired");

        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.EXPIRED);
        verify(reservationRepository).save(reservation);
    }

    private ReservationRequest reservationRequest(String licensePlate, LocalDateTime reservedFrom) {
        ReservationRequest request = new ReservationRequest();
        request.setLicensePlate(licensePlate);
        request.setVehicleType(VehicleType.CAR);
        request.setReservedFrom(reservedFrom);
        return request;
    }
}
