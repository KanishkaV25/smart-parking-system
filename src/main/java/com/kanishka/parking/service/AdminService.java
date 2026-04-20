package com.kanishka.parking.service;

import com.kanishka.parking.dto.AdminParkingSpotDTO;
import com.kanishka.parking.dto.AdminParkingSpotRequest;
import com.kanishka.parking.dto.AdminParkingSpotStatusRequest;
import com.kanishka.parking.dto.AdminUserDTO;
import com.kanishka.parking.dto.AuditLogDTO;
import com.kanishka.parking.dto.PricingConfigDTO;
import com.kanishka.parking.exception.BadRequestException;
import com.kanishka.parking.exception.ResourceNotFoundException;
import com.kanishka.parking.model.AuditLog;
import com.kanishka.parking.model.ParkingSpot;
import com.kanishka.parking.model.SpotStatus;
import com.kanishka.parking.model.User;
import com.kanishka.parking.model.VehicleType;
import com.kanishka.parking.repository.AuditLogRepository;
import com.kanishka.parking.repository.ParkingSpotRepository;
import com.kanishka.parking.repository.TicketRepository;
import com.kanishka.parking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final ParkingSpotRepository parkingSpotRepository;
    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;
    private final AuditLogRepository auditLogRepository;
    private final PricingService pricingService;

    @Transactional(readOnly = true)
    public List<AdminParkingSpotDTO> getParkingSpots() {
        return parkingSpotRepository.findAll().stream()
                .sorted(Comparator.comparing(ParkingSpot::getSpotNumber))
                .map(this::toSpotDTO)
                .toList();
    }

    @Transactional
    public AdminParkingSpotDTO addParkingSpot(AdminParkingSpotRequest request) {
        if (parkingSpotRepository.existsBySpotNumber(request.getSpotNumber())) {
            throw new BadRequestException("Spot number already exists: " + request.getSpotNumber());
        }

        ParkingSpot spot = ParkingSpot.builder()
                .spotNumber(request.getSpotNumber())
                .type(request.getType())
                .status(request.getStatus())
                .build();
        return toSpotDTO(parkingSpotRepository.save(spot));
    }

    @Transactional
    public AdminParkingSpotDTO updateParkingSpot(Long id, AdminParkingSpotRequest request) {
        ParkingSpot spot = getSpot(id);
        if (!spot.getSpotNumber().equals(request.getSpotNumber())
                && parkingSpotRepository.existsBySpotNumber(request.getSpotNumber())) {
            throw new BadRequestException("Spot number already exists: " + request.getSpotNumber());
        }
        if (spot.getStatus() == SpotStatus.OCCUPIED && request.getStatus() != SpotStatus.OCCUPIED) {
            throw new BadRequestException("Occupied spots cannot be changed until the active ticket exits");
        }

        spot.setSpotNumber(request.getSpotNumber());
        spot.setType(request.getType());
        spot.setStatus(request.getStatus());
        return toSpotDTO(parkingSpotRepository.save(spot));
    }

    @Transactional
    public AdminParkingSpotDTO updateParkingSpotStatus(Long id, AdminParkingSpotStatusRequest request) {
        ParkingSpot spot = getSpot(id);
        if (spot.getStatus() == SpotStatus.OCCUPIED && request.getStatus() != SpotStatus.OCCUPIED) {
            throw new BadRequestException("Occupied spots cannot be enabled, disabled, or marked maintenance until the vehicle exits");
        }
        spot.setStatus(request.getStatus());
        return toSpotDTO(parkingSpotRepository.save(spot));
    }

    @Transactional
    public void deleteParkingSpot(Long id) {
        ParkingSpot spot = getSpot(id);
        if (spot.getStatus() == SpotStatus.OCCUPIED || ticketRepository.existsBySpot_IdAndActiveTrue(id)) {
            throw new BadRequestException("Cannot delete a spot with an active parking ticket");
        }
        parkingSpotRepository.delete(spot);
    }

    @Transactional(readOnly = true)
    public List<AdminUserDTO> getUsers() {
        return userRepository.findAll().stream()
                .sorted(Comparator.comparing(User::getUsername))
                .map(this::toUserDTO)
                .toList();
    }

    @Transactional
    public AdminUserDTO updateUserRole(Long id, com.kanishka.parking.model.Role role) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        user.setRole(role);
        return toUserDTO(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public List<PricingConfigDTO> getPricingRules() {
        return pricingService.getPricingConfigs();
    }

    @Transactional
    public PricingConfigDTO updatePricingRule(VehicleType vehicleType, PricingConfigDTO request) {
        return pricingService.updatePricingConfig(vehicleType, request);
    }

    @Transactional(readOnly = true)
    public List<AuditLogDTO> getAuditLogs() {
        return auditLogRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toAuditLogDTO)
                .toList();
    }

    private ParkingSpot getSpot(Long id) {
        return parkingSpotRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Parking spot not found with id: " + id));
    }

    private AdminParkingSpotDTO toSpotDTO(ParkingSpot spot) {
        return AdminParkingSpotDTO.builder()
                .id(spot.getId())
                .spotNumber(spot.getSpotNumber())
                .type(spot.getType())
                .status(spot.getStatus())
                .build();
    }

    private AdminUserDTO toUserDTO(User user) {
        return AdminUserDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .role(user.getRole())
                .enabled(user.isEnabled())
                .build();
    }

    private AuditLogDTO toAuditLogDTO(AuditLog auditLog) {
        return AuditLogDTO.builder()
                .id(auditLog.getId())
                .action(auditLog.getAction())
                .username(auditLog.getUsername())
                .details(auditLog.getDetails())
                .createdAt(auditLog.getCreatedAt())
                .build();
    }
}
