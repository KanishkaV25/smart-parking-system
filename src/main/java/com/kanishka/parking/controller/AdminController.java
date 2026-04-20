package com.kanishka.parking.controller;

import com.kanishka.parking.dto.AdminParkingSpotDTO;
import com.kanishka.parking.dto.AdminParkingSpotRequest;
import com.kanishka.parking.dto.AdminParkingSpotStatusRequest;
import com.kanishka.parking.dto.AdminUserDTO;
import com.kanishka.parking.dto.AdminUserRoleRequest;
import com.kanishka.parking.dto.AuditLogDTO;
import com.kanishka.parking.dto.PricingConfigDTO;
import com.kanishka.parking.model.VehicleType;
import com.kanishka.parking.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/spots")
    public ResponseEntity<List<AdminParkingSpotDTO>> getParkingSpots() {
        return ResponseEntity.ok(adminService.getParkingSpots());
    }

    @PostMapping("/spots")
    public ResponseEntity<AdminParkingSpotDTO> addParkingSpot(@Valid @RequestBody AdminParkingSpotRequest request) {
        return ResponseEntity.ok(adminService.addParkingSpot(request));
    }

    @PutMapping("/spots/{id}")
    public ResponseEntity<AdminParkingSpotDTO> updateParkingSpot(
            @PathVariable Long id,
            @Valid @RequestBody AdminParkingSpotRequest request
    ) {
        return ResponseEntity.ok(adminService.updateParkingSpot(id, request));
    }

    @PutMapping("/spots/{id}/status")
    public ResponseEntity<AdminParkingSpotDTO> updateParkingSpotStatus(
            @PathVariable Long id,
            @Valid @RequestBody AdminParkingSpotStatusRequest request
    ) {
        return ResponseEntity.ok(adminService.updateParkingSpotStatus(id, request));
    }

    @DeleteMapping("/spots/{id}")
    public ResponseEntity<Void> deleteParkingSpot(@PathVariable Long id) {
        adminService.deleteParkingSpot(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/users")
    public ResponseEntity<List<AdminUserDTO>> getUsers() {
        return ResponseEntity.ok(adminService.getUsers());
    }

    @PutMapping("/users/{id}/role")
    public ResponseEntity<AdminUserDTO> updateUserRole(
            @PathVariable Long id,
            @Valid @RequestBody AdminUserRoleRequest request
    ) {
        return ResponseEntity.ok(adminService.updateUserRole(id, request.getRole()));
    }

    @GetMapping("/pricing")
    public ResponseEntity<List<PricingConfigDTO>> getPricingRules() {
        return ResponseEntity.ok(adminService.getPricingRules());
    }

    @PutMapping("/pricing/{vehicleType}")
    public ResponseEntity<PricingConfigDTO> updatePricingRule(
            @PathVariable VehicleType vehicleType,
            @Valid @RequestBody PricingConfigDTO request
    ) {
        return ResponseEntity.ok(adminService.updatePricingRule(vehicleType, request));
    }

    @GetMapping("/audit-logs")
    public ResponseEntity<List<AuditLogDTO>> getAuditLogs() {
        return ResponseEntity.ok(adminService.getAuditLogs());
    }
}
