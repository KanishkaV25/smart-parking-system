package com.kanishka.parking.config;

import com.kanishka.parking.dto.AuthRequest;
import com.kanishka.parking.model.ParkingSpot;
import com.kanishka.parking.model.PricingConfig;
import com.kanishka.parking.model.Role;
import com.kanishka.parking.model.SpotStatus;
import com.kanishka.parking.model.VehicleType;
import com.kanishka.parking.repository.ParkingSpotRepository;
import com.kanishka.parking.repository.PricingConfigRepository;
import com.kanishka.parking.service.AuthenticationService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    @Bean
    public CommandLineRunner commandLineRunner(
            AuthenticationService authService,
            ParkingSpotRepository parkingSpotRepository,
            PricingConfigRepository pricingConfigRepository
    ) {
        return args -> {
            // Initialize Admin
            try {
                AuthRequest admin = new AuthRequest();
                admin.setUsername("admin");
                admin.setPassword("admin123");
                authService.register(admin, Role.ADMIN);
                System.out.println("Admin user created: admin / admin123");
            } catch (Exception e) {
                System.out.println("Admin already exists");
            }

            // Initialize Parking Spots
            if (parkingSpotRepository.count() == 0) {
                for (int i = 1; i <= 10; i++) {
                    parkingSpotRepository.save(ParkingSpot.builder()
                            .spotNumber("A" + i)
                            .type(VehicleType.CAR)
                            .status(SpotStatus.AVAILABLE)
                            .build());
                }
                for (int i = 1; i <= 5; i++) {
                    parkingSpotRepository.save(ParkingSpot.builder()
                            .spotNumber("B" + i)
                            .type(VehicleType.BIKE)
                            .status(SpotStatus.AVAILABLE)
                            .build());
                }
                for (int i = 1; i <= 4; i++) {
                    parkingSpotRepository.save(ParkingSpot.builder()
                            .spotNumber("S" + i)
                            .type(VehicleType.SUV)
                            .status(SpotStatus.AVAILABLE)
                            .build());
                }
                for (int i = 1; i <= 3; i++) {
                    parkingSpotRepository.save(ParkingSpot.builder()
                            .spotNumber("E" + i)
                            .type(VehicleType.EV)
                            .status(SpotStatus.AVAILABLE)
                            .build());
                }
                System.out.println("Initialized 22 Parking Spots");
            }

            seedPricingConfig(pricingConfigRepository, VehicleType.BIKE, 5.0, 60.0, 100.0);
            seedPricingConfig(pricingConfigRepository, VehicleType.CAR, 10.0, 120.0, 200.0);
            seedPricingConfig(pricingConfigRepository, VehicleType.SUV, 15.0, 180.0, 300.0);
            seedPricingConfig(pricingConfigRepository, VehicleType.EV, 12.0, 150.0, 250.0);
        };
    }

    private void seedPricingConfig(
            PricingConfigRepository pricingConfigRepository,
            VehicleType vehicleType,
            double hourlyRate,
            double dailyMaxCharge,
            double lostTicketFee
    ) {
        if (pricingConfigRepository.existsByVehicleType(vehicleType)) {
            return;
        }

        pricingConfigRepository.save(PricingConfig.builder()
                .vehicleType(vehicleType)
                .hourlyRate(hourlyRate)
                .gracePeriodMinutes(15)
                .dailyMaxCharge(dailyMaxCharge)
                .peakMultiplier(1.5)
                .morningPeakStartHour(8)
                .morningPeakEndHour(10)
                .eveningPeakStartHour(17)
                .eveningPeakEndHour(20)
                .lostTicketFee(lostTicketFee)
                .build());
    }
}
