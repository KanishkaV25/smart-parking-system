package com.kanishka.parking.strategy;

import com.kanishka.parking.model.ParkingSpot;
import com.kanishka.parking.model.SpotStatus;
import com.kanishka.parking.model.VehicleType;
import com.kanishka.parking.repository.ParkingSpotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class NearestAvailableStrategy implements SpotAllocationStrategy {

    private final ParkingSpotRepository parkingSpotRepository;

    @Override
    public Optional<ParkingSpot> findSpot(VehicleType vehicleType) {
        // Strategy: Find the first available spot ordered by spot number (e.g., A1, A2...)
        return parkingSpotRepository.findFirstByStatusAndTypeOrderBySpotNumberAsc(SpotStatus.AVAILABLE, vehicleType);
    }
}
