package com.kanishka.parking.service;

import com.kanishka.parking.model.ParkingSpot;
import com.kanishka.parking.model.PricingConfig;
import com.kanishka.parking.model.Ticket;
import com.kanishka.parking.model.Vehicle;
import com.kanishka.parking.model.VehicleType;
import com.kanishka.parking.repository.PricingConfigRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PricingServiceTest {

    @Mock
    private PricingConfigRepository pricingConfigRepository;

    @Test
    void appliesDifferentHourlyRatesForVehicleTypes() {
        PricingService pricingService = new PricingService(pricingConfigRepository);
        LocalDateTime entry = LocalDateTime.of(2026, 1, 1, 11, 0);
        LocalDateTime exit = entry.plusMinutes(65);

        assertFee(pricingService, VehicleType.BIKE, 5.0, entry, exit, 10.0);
        assertFee(pricingService, VehicleType.CAR, 10.0, entry, exit, 20.0);
        assertFee(pricingService, VehicleType.SUV, 15.0, entry, exit, 30.0);
        assertFee(pricingService, VehicleType.EV, 12.0, entry, exit, 24.0);
    }

    private void assertFee(
            PricingService pricingService,
            VehicleType vehicleType,
            double hourlyRate,
            LocalDateTime entry,
            LocalDateTime exit,
            double expectedFee
    ) {
        when(pricingConfigRepository.findByVehicleType(vehicleType))
                .thenReturn(Optional.of(config(vehicleType, hourlyRate)));

        Ticket ticket = Ticket.builder()
                .vehicle(Vehicle.builder().licensePlate(vehicleType.name()).type(vehicleType).build())
                .spot(ParkingSpot.builder().spotNumber(vehicleType.name()).type(vehicleType).build())
                .entryTime(entry)
                .active(true)
                .build();

        pricingService.applyParkingFee(ticket, exit);

        assertThat(ticket.getFee()).isEqualTo(expectedFee);
        assertThat(ticket.getHourlyRate()).isEqualTo(hourlyRate);
        assertThat(ticket.getBillableHours()).isEqualTo(2L);
    }

    private PricingConfig config(VehicleType vehicleType, double hourlyRate) {
        return PricingConfig.builder()
                .vehicleType(vehicleType)
                .hourlyRate(hourlyRate)
                .gracePeriodMinutes(15)
                .dailyMaxCharge(500.0)
                .peakMultiplier(1.5)
                .morningPeakStartHour(8)
                .morningPeakEndHour(10)
                .eveningPeakStartHour(17)
                .eveningPeakEndHour(20)
                .lostTicketFee(100.0)
                .build();
    }
}
