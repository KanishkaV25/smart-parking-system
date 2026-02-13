package com.kanishka.parking.repository;

import com.kanishka.parking.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    
    @Query("SELECT SUM(t.fee) FROM Ticket t WHERE t.exitTime BETWEEN :start AND :end")
    Double calculateRevenueBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    long countByActiveTrue();
}
