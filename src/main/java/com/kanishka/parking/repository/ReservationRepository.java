package com.kanishka.parking.repository;

import com.kanishka.parking.model.ParkingSpot;
import com.kanishka.parking.model.Reservation;
import com.kanishka.parking.model.ReservationStatus;
import com.kanishka.parking.model.VehicleType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    @Query("""
            select r.spot.id from Reservation r
            where r.status = com.kanishka.parking.model.ReservationStatus.ACTIVE
              and r.reservedFrom <= :windowEnd
              and r.expiresAt >= :windowStart
            """)
    List<Long> findReservedSpotIdsBetween(
            @Param("windowStart") LocalDateTime windowStart,
            @Param("windowEnd") LocalDateTime windowEnd
    );

    boolean existsBySpotAndStatusAndReservedFromLessThanEqualAndExpiresAtGreaterThanEqual(
            ParkingSpot spot,
            ReservationStatus status,
            LocalDateTime windowEnd,
            LocalDateTime windowStart
    );

    @Modifying
    @Query("""
            update Reservation r
               set r.status = com.kanishka.parking.model.ReservationStatus.EXPIRED
             where r.status = com.kanishka.parking.model.ReservationStatus.ACTIVE
               and r.expiresAt < :now
            """)
    int expireOverdueReservations(@Param("now") LocalDateTime now);

    List<Reservation> findByStatusAndExpiresAtBefore(ReservationStatus status, LocalDateTime now);

    boolean existsByLicensePlateAndStatus(String licensePlate, ReservationStatus status);

    List<Reservation> findByUser_UsernameOrderByReservedFromDesc(String username);
}
