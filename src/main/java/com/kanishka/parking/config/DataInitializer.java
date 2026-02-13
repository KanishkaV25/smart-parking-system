package com.kanishka.parking.config;

import com.kanishka.parking.dto.AuthRequest;
import com.kanishka.parking.model.ParkingSpot;
import com.kanishka.parking.model.Role;
import com.kanishka.parking.model.SpotStatus;
import com.kanishka.parking.model.VehicleType;
import com.kanishka.parking.repository.ParkingSpotRepository;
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
            ParkingSpotRepository parkingSpotRepository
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
                System.out.println("Initialized 15 Parking Spots");
            }
        };
    }
}
