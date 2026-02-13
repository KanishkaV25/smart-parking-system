package com.kanishka.parking.repository;

import com.kanishka.parking.model.ParkingSpot;
import com.kanishka.parking.model.SpotStatus;
import com.kanishka.parking.model.VehicleType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ParkingSpotRepository extends JpaRepository<ParkingSpot, Long> {
    
    Optional<ParkingSpot> findFirstByStatusAndTypeOrderBySpotNumberAsc(SpotStatus status, VehicleType type);
    
    long countByStatus(SpotStatus status);

    boolean existsBySpotNumber(String spotNumber);
}
