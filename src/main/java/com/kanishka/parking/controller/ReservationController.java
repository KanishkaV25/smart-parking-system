package com.kanishka.parking.controller;

import com.kanishka.parking.dto.ReservationRequest;
import com.kanishka.parking.dto.ReservationResponseDTO;
import com.kanishka.parking.dto.TicketResponseDTO;
import com.kanishka.parking.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/reserve")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping
    public ResponseEntity<ReservationResponseDTO> reserveSpot(@Valid @RequestBody ReservationRequest request) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return ResponseEntity.ok(reservationService.reserveSpot(request, username));
    }

    @DeleteMapping("/{id}/cancel")
    public ResponseEntity<ReservationResponseDTO> cancelReservation(@PathVariable Long id) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return ResponseEntity.ok(reservationService.cancelReservation(id, username));
    }

    @PostMapping("/{id}/checkin")
    public ResponseEntity<TicketResponseDTO> checkInReservation(@PathVariable Long id) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return ResponseEntity.ok(reservationService.checkInReservation(id, username));
    }

    @GetMapping
    public ResponseEntity<List<ReservationResponseDTO>> getMyReservations() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return ResponseEntity.ok(reservationService.getMyReservations(username));
    }
}
