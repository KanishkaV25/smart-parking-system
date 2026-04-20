package com.kanishka.parking.strategy;

import com.kanishka.parking.model.ParkingSpot;
import com.kanishka.parking.model.SpotStatus;
import com.kanishka.parking.model.VehicleType;
import com.kanishka.parking.repository.ParkingSpotRepository;
import com.kanishka.parking.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class NearestAvailableStrategy implements SpotAllocationStrategy {

    private final ParkingSpotRepository parkingSpotRepository;
    private final ReservationRepository reservationRepository;

    @Override
    public Optional<ParkingSpot> findSpot(VehicleType vehicleType) {
        return findSpot(vehicleType, LocalDateTime.now());
    }

    @Override
    public Optional<ParkingSpot> findSpot(VehicleType vehicleType, LocalDateTime requestedAt) {
        // Strategy: Find the first available spot ordered by spot number (e.g., A1, A2...)
        List<Long> reservedSpotIds = reservationRepository.findReservedSpotIdsBetween(requestedAt, requestedAt.plusMinutes(15));
        if (!reservedSpotIds.isEmpty()) {
            return parkingSpotRepository.findFirstByStatusAndTypeAndIdNotInOrderBySpotNumberAsc(SpotStatus.AVAILABLE, vehicleType, reservedSpotIds);
        }
        return parkingSpotRepository.findFirstByStatusAndTypeOrderBySpotNumberAsc(SpotStatus.AVAILABLE, vehicleType);
    }
}
