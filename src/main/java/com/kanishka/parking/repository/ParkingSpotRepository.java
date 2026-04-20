package com.kanishka.parking.repository;

import com.kanishka.parking.model.ParkingSpot;
import com.kanishka.parking.model.SpotStatus;
import com.kanishka.parking.model.VehicleType;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import java.util.Collection;
import java.util.Optional;

public interface ParkingSpotRepository extends JpaRepository<ParkingSpot, Long> {
    
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<ParkingSpot> findFirstByStatusAndTypeOrderBySpotNumberAsc(SpotStatus status, VehicleType type);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<ParkingSpot> findFirstByStatusAndTypeAndIdNotInOrderBySpotNumberAsc(
            SpotStatus status,
            VehicleType type,
            Collection<Long> reservedSpotIds
    );
    
    long countByStatus(SpotStatus status);

    boolean existsBySpotNumber(String spotNumber);
}
