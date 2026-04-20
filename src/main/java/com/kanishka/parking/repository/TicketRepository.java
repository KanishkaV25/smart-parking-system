package com.kanishka.parking.repository;

import com.kanishka.parking.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    
    @Query("SELECT SUM(t.fee) FROM Ticket t WHERE t.exitTime BETWEEN :start AND :end")
    Double calculateRevenueBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    long countByActiveTrue();

    Optional<Ticket> findByVehicle_LicensePlateAndActiveTrue(String licensePlate);

    boolean existsBySpot_IdAndActiveTrue(Long spotId);

    List<Ticket> findByEntryTimeLessThanEqualAndExitTimeGreaterThanEqual(LocalDateTime hourEnd, LocalDateTime hourStart);

    List<Ticket> findByEntryTimeLessThanEqualAndActiveTrue(LocalDateTime hourEnd);

    List<Ticket> findByEntryTimeBetween(LocalDateTime start, LocalDateTime end);

    List<Ticket> findByExitTimeIsNotNull();
}
