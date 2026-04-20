package com.kanishka.parking.controller;

import com.kanishka.parking.dto.AdminParkingSpotDTO;
import com.kanishka.parking.dto.DashboardStatsDTO;
import com.kanishka.parking.dto.ParkingRequest;
import com.kanishka.parking.dto.TicketResponseDTO;
import com.kanishka.parking.service.ParkingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/park")
@RequiredArgsConstructor
public class ParkingController {

    private final ParkingService parkingService;

    @PostMapping("/entry")
    public ResponseEntity<TicketResponseDTO> parkVehicle(@Valid @RequestBody ParkingRequest request) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return ResponseEntity.ok(parkingService.parkVehicle(request, username));
    }

    @PostMapping("/exit/{ticketId}")
    public ResponseEntity<TicketResponseDTO> exitVehicle(@PathVariable Long ticketId) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return ResponseEntity.ok(parkingService.exitVehicle(ticketId, username));
    }

    @PostMapping("/lost-ticket/{licensePlate}")
    public ResponseEntity<TicketResponseDTO> processLostTicket(@PathVariable String licensePlate) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return ResponseEntity.ok(parkingService.processLostTicket(licensePlate, username));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardStatsDTO> getDashboardStats() {
        return ResponseEntity.ok(parkingService.getDashboardStats());
    }

    @GetMapping("/tickets")
    public ResponseEntity<List<TicketResponseDTO>> getTickets() {
        return ResponseEntity.ok(parkingService.getTickets());
    }

    @GetMapping("/spots")
    public ResponseEntity<List<AdminParkingSpotDTO>> getParkingSpots() {
        return ResponseEntity.ok(parkingService.getParkingSpots());
    }
}
