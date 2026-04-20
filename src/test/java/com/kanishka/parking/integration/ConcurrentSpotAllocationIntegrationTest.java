package com.kanishka.parking.integration;

import com.kanishka.parking.dto.ParkingRequest;
import com.kanishka.parking.exception.ParkingLotFullException;
import com.kanishka.parking.model.ParkingSpot;
import com.kanishka.parking.model.SpotStatus;
import com.kanishka.parking.model.VehicleType;
import com.kanishka.parking.repository.AuditLogRepository;
import com.kanishka.parking.repository.ParkingSpotRepository;
import com.kanishka.parking.repository.ReservationRepository;
import com.kanishka.parking.repository.TicketRepository;
import com.kanishka.parking.repository.VehicleRepository;
import com.kanishka.parking.service.ParkingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ConcurrentSpotAllocationIntegrationTest {

    @Autowired
    private ParkingService parkingService;

    @Autowired
    private ParkingSpotRepository parkingSpotRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @BeforeEach
    void setUp() {
        auditLogRepository.deleteAll();
        reservationRepository.deleteAll();
        ticketRepository.deleteAll();
        vehicleRepository.deleteAll();
        parkingSpotRepository.deleteAll();
        parkingSpotRepository.saveAndFlush(ParkingSpot.builder()
                .spotNumber("A1")
                .type(VehicleType.CAR)
                .status(SpotStatus.AVAILABLE)
                .build());
    }

    @Test
    void twoConcurrentEntryRequestsCannotReceiveSameSingleSpot() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        Callable<String> first = parkingAttempt("KA01AB1111", ready, start);
        Callable<String> second = parkingAttempt("KA01AB2222", ready, start);

        Future<String> firstResult = executor.submit(first);
        Future<String> secondResult = executor.submit(second);

        assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
        start.countDown();

        List<String> results = List.of(firstResult.get(10, TimeUnit.SECONDS), secondResult.get(10, TimeUnit.SECONDS));
        executor.shutdownNow();

        assertThat(results).containsExactlyInAnyOrder("PARKED", "FULL");
        assertThat(ticketRepository.countByActiveTrue()).isEqualTo(1);
        assertThat(parkingSpotRepository.findAll()).singleElement()
                .extracting(ParkingSpot::getStatus)
                .isEqualTo(SpotStatus.OCCUPIED);
    }

    private Callable<String> parkingAttempt(String licensePlate, CountDownLatch ready, CountDownLatch start) {
        return () -> {
            ready.countDown();
            start.await();
            try {
                parkingService.parkVehicle(request(licensePlate), "operator");
                return "PARKED";
            } catch (ParkingLotFullException ex) {
                return "FULL";
            }
        };
    }

    private ParkingRequest request(String licensePlate) {
        ParkingRequest request = new ParkingRequest();
        request.setLicensePlate(licensePlate);
        request.setVehicleType(VehicleType.CAR);
        return request;
    }
}
