package com.kanishka.parking.repository;

import com.kanishka.parking.model.PricingConfig;
import com.kanishka.parking.model.VehicleType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PricingConfigRepository extends JpaRepository<PricingConfig, Long> {
    Optional<PricingConfig> findByVehicleType(VehicleType vehicleType);

    boolean existsByVehicleType(VehicleType vehicleType);
}
