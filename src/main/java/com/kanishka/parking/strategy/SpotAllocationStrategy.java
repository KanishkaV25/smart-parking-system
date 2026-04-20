package com.kanishka.parking.strategy;

import com.kanishka.parking.model.ParkingSpot;
import com.kanishka.parking.model.VehicleType;
import java.time.LocalDateTime;
import java.util.Optional;

public interface SpotAllocationStrategy {
    Optional<ParkingSpot> findSpot(VehicleType vehicleType);

    Optional<ParkingSpot> findSpot(VehicleType vehicleType, LocalDateTime requestedAt);
}
