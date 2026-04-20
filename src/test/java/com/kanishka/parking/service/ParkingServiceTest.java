package com.kanishka.parking.service;

import com.kanishka.parking.dto.ParkingRequest;
import com.kanishka.parking.dto.TicketResponseDTO;
import com.kanishka.parking.event.ParkingEvent;
import com.kanishka.parking.exception.ParkingLotFullException;
import com.kanishka.parking.mapper.DashboardMapper;
import com.kanishka.parking.mapper.TicketMapper;
import com.kanishka.parking.model.ParkingSpot;
import com.kanishka.parking.model.SpotStatus;
import com.kanishka.parking.model.Ticket;
import com.kanishka.parking.model.Vehicle;
import com.kanishka.parking.model.VehicleType;
import com.kanishka.parking.repository.AuditLogRepository;
import com.kanishka.parking.repository.ParkingSpotRepository;
import com.kanishka.parking.repository.TicketRepository;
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
class ParkingServiceTest {

    @Mock
    private ParkingSpotRepository parkingSpotRepository;

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private AuditLogRepository auditLogRepository;

    @Mock
    private SpotAllocationStrategy spotAllocationStrategy;

    @Mock
    private DashboardMapper dashboardMapper;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @Mock
    private PricingService pricingService;

    private ParkingService parkingService;

    @BeforeEach
    void setUp() {
        parkingService = new ParkingService(
                parkingSpotRepository,
                vehicleRepository,
                ticketRepository,
                auditLogRepository,
                spotAllocationStrategy,
                new TicketMapper(),
                dashboardMapper,
                eventPublisher,
                pricingService
        );
    }

    @Test
    void parkVehicleAllocatesSpotAndCreatesTicket() {
        ParkingRequest request = parkingRequest("KA01AB1234", VehicleType.CAR);
        ParkingSpot spot = ParkingSpot.builder()
                .spotNumber("A1")
                .type(VehicleType.CAR)
                .status(SpotStatus.AVAILABLE)
                .build();
        Vehicle vehicle = Vehicle.builder()
                .licensePlate("KA01AB1234")
                .type(VehicleType.CAR)
                .build();

        when(spotAllocationStrategy.findSpot(VehicleType.CAR)).thenReturn(Optional.of(spot));
        when(vehicleRepository.findByLicensePlate("KA01AB1234")).thenReturn(Optional.empty());
        when(vehicleRepository.save(any(Vehicle.class))).thenReturn(vehicle);
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TicketResponseDTO response = parkingService.parkVehicle(request, "operator");

        assertThat(response.getSpotNumber()).isEqualTo("A1");
        assertThat(response.getLicensePlate()).isEqualTo("KA01AB1234");
        assertThat(response.getStatus()).isEqualTo("ACTIVE");
        assertThat(spot.getStatus()).isEqualTo(SpotStatus.OCCUPIED);
        verify(parkingSpotRepository).save(spot);
        verify(eventPublisher).publishEvent(any(ParkingEvent.class));
    }

    @Test
    void exitVehicleCalculatesFeeAndFreesSpot() {
        ParkingSpot spot = ParkingSpot.builder()
                .spotNumber("A1")
                .type(VehicleType.CAR)
                .status(SpotStatus.OCCUPIED)
                .build();
        Vehicle vehicle = Vehicle.builder()
                .licensePlate("KA01AB1234")
                .type(VehicleType.CAR)
                .build();
        Ticket ticket = Ticket.builder()
                .vehicle(vehicle)
                .spot(spot)
                .entryTime(LocalDateTime.now().minusHours(2))
                .active(true)
                .build();
        ticket.setId(7L);

        when(ticketRepository.findById(7L)).thenReturn(Optional.of(ticket));
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocation -> invocation.getArgument(0));

        org.mockito.Mockito.doAnswer(invocation -> {
            Ticket pricedTicket = invocation.getArgument(0);
            pricedTicket.setFee(20.0);
            return null;
        }).when(pricingService).applyParkingFee(any(Ticket.class), any(LocalDateTime.class));

        TicketResponseDTO response = parkingService.exitVehicle(7L, "operator");

        assertThat(response.getFee()).isEqualTo(20.0);
        assertThat(response.getStatus()).isEqualTo("COMPLETED");
        assertThat(spot.getStatus()).isEqualTo(SpotStatus.AVAILABLE);
        verify(parkingSpotRepository).save(spot);
    }

    @Test
    void parkVehicleThrowsParkingFullWhenNoSpotCanBeLocked() {
        ParkingRequest request = parkingRequest("KA01AB1234", VehicleType.CAR);
        when(spotAllocationStrategy.findSpot(VehicleType.CAR)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> parkingService.parkVehicle(request, "operator"))
                .isInstanceOf(ParkingLotFullException.class)
                .hasMessageContaining("No spot available");
    }

    private ParkingRequest parkingRequest(String licensePlate, VehicleType vehicleType) {
        ParkingRequest request = new ParkingRequest();
        request.setLicensePlate(licensePlate);
        request.setVehicleType(vehicleType);
        return request;
    }
}
