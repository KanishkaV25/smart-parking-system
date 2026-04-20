package com.kanishka.parking.service;

import com.kanishka.parking.dto.AdminParkingSpotDTO;
import com.kanishka.parking.dto.DashboardStatsDTO;
import com.kanishka.parking.dto.ParkingRequest;
import com.kanishka.parking.dto.TicketResponseDTO;
import com.kanishka.parking.event.ParkingEvent;
import com.kanishka.parking.exception.ParkingLotFullException;
import com.kanishka.parking.mapper.DashboardMapper;
import com.kanishka.parking.mapper.TicketMapper;
import com.kanishka.parking.model.*;
import com.kanishka.parking.repository.*;
import com.kanishka.parking.strategy.SpotAllocationStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class ParkingService {

    private final ParkingSpotRepository parkingSpotRepository;
    private final VehicleRepository vehicleRepository;
    private final TicketRepository ticketRepository;
    private final AuditLogRepository auditLogRepository;
    private final SpotAllocationStrategy spotAllocationStrategy;
    private final TicketMapper ticketMapper;
    private final DashboardMapper dashboardMapper;
    private final ApplicationEventPublisher eventPublisher;
    private final PricingService pricingService;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public TicketResponseDTO parkVehicle(ParkingRequest request, String username) {
        // 1. Find Spot using Strategy
        ParkingSpot spot = spotAllocationStrategy.findSpot(request.getVehicleType())
                .orElseThrow(() -> new ParkingLotFullException("No spot available for " + request.getVehicleType()));

        // 2. Find or Create Vehicle
        Vehicle vehicle = vehicleRepository.findByLicensePlate(request.getLicensePlate())
                .orElseGet(() -> vehicleRepository.save(Vehicle.builder()
                        .licensePlate(request.getLicensePlate())
                        .type(request.getVehicleType())
                        .build()));

        // 3. Mark Spot Occupied
        spot.setStatus(SpotStatus.OCCUPIED);
        parkingSpotRepository.save(spot);

        // 4. Create Ticket
        Ticket ticket = Ticket.builder()
                .vehicle(vehicle)
                .spot(spot)
                .entryTime(LocalDateTime.now())
                .active(true)
                .build();
        ticketRepository.save(ticket);

        // 5. Fire Event (Audit Log handled asynchronously)
        eventPublisher.publishEvent(new ParkingEvent(this, "PARK", username, 
            "Vehicle " + vehicle.getLicensePlate() + " parked at " + spot.getSpotNumber()));

        return ticketMapper.toDTO(ticket);
    }

    @Transactional
    public TicketResponseDTO exitVehicle(Long ticketId, String username) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new com.kanishka.parking.exception.ResourceNotFoundException("Ticket not found with id: " + ticketId));

        if (!ticket.isActive()) {
            throw new com.kanishka.parking.exception.BadRequestException("Ticket already paid/closed");
        }

        // 1. Calculate Fee
        LocalDateTime exitTime = LocalDateTime.now();
        ticket.setExitTime(exitTime);
        pricingService.applyParkingFee(ticket, exitTime);
        ticket.setActive(false);

        // 2. Free Spot
        ParkingSpot spot = ticket.getSpot();
        spot.setStatus(SpotStatus.AVAILABLE);
        parkingSpotRepository.save(spot);
        ticketRepository.save(ticket);

        // 3. Fire Event
        eventPublisher.publishEvent(new ParkingEvent(this, "EXIT", username, 
            "Vehicle " + ticket.getVehicle().getLicensePlate() + " exited from " + spot.getSpotNumber() + ". Fee: " + ticket.getFee()));

        return ticketMapper.toDTO(ticket);
    }

    @Transactional
    public TicketResponseDTO processLostTicket(String licensePlate, String username) {
        Ticket ticket = ticketRepository.findByVehicle_LicensePlateAndActiveTrue(licensePlate)
                .orElseThrow(() -> new com.kanishka.parking.exception.ResourceNotFoundException("Active ticket not found for vehicle: " + licensePlate));

        LocalDateTime exitTime = LocalDateTime.now();
        ticket.setExitTime(exitTime);
        pricingService.applyLostTicketFee(ticket);
        ticket.setActive(false);

        ParkingSpot spot = ticket.getSpot();
        spot.setStatus(SpotStatus.AVAILABLE);
        parkingSpotRepository.save(spot);
        ticketRepository.save(ticket);

        eventPublisher.publishEvent(new ParkingEvent(this, "LOST_TICKET", username,
            "Lost ticket processed for vehicle " + ticket.getVehicle().getLicensePlate() + ". Fee: " + ticket.getFee()));

        return ticketMapper.toDTO(ticket);
    }

    public DashboardStatsDTO getDashboardStats() {
        long totalSpots = parkingSpotRepository.count();
        long availableSpots = parkingSpotRepository.countByStatus(SpotStatus.AVAILABLE);
        long occupiedSpots = parkingSpotRepository.countByStatus(SpotStatus.OCCUPIED);
        
        // Calculate today's revenue
        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = LocalDate.now().atTime(23, 59, 59);
        Double revenue = ticketRepository.calculateRevenueBetween(start, end);
        if (revenue == null) revenue = 0.0;

        long activeTickets = ticketRepository.countByActiveTrue();

        List<Ticket> allTickets = ticketRepository.findAll();

        List<DashboardStatsDTO.DailyRevenueDTO> dailyRevenue = buildDailyRevenueLast7Days();
        List<DashboardStatsDTO.HourlyOccupancyDTO> hourlyOccupancy = buildHourlyOccupancyToday(allTickets, totalSpots);
        List<DashboardStatsDTO.PeakUsageHourDTO> peakUsageHours = hourlyOccupancy.stream()
                .sorted(Comparator.comparing(DashboardStatsDTO.HourlyOccupancyDTO::getOccupancyPercentage).reversed())
                .limit(3)
                .map(hour -> DashboardStatsDTO.PeakUsageHourDTO.builder()
                        .hour(hour.getHour())
                        .occupancyPercentage(hour.getOccupancyPercentage())
                        .build())
                .toList();
        Double averageDuration = calculateAverageParkingDuration(allTickets);
        List<DashboardStatsDTO.VehicleTypeBreakdownDTO> vehicleTypeBreakdown = buildVehicleTypeBreakdown(allTickets);
        List<DashboardStatsDTO.ActivityFeedDTO> recentActivity = buildRecentActivity();

        return dashboardMapper.toDTO(
                totalSpots,
                availableSpots,
                occupiedSpots,
                revenue,
                activeTickets,
                dailyRevenue,
                hourlyOccupancy,
                peakUsageHours,
                averageDuration,
                vehicleTypeBreakdown,
                recentActivity
        );
    }

    @Transactional(readOnly = true)
    public List<TicketResponseDTO> getTickets() {
        return ticketRepository.findAll().stream()
                .sorted(Comparator.comparing(Ticket::getEntryTime).reversed())
                .map(ticketMapper::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AdminParkingSpotDTO> getParkingSpots() {
        return parkingSpotRepository.findAll().stream()
                .sorted(Comparator.comparing(ParkingSpot::getSpotNumber))
                .map(spot -> AdminParkingSpotDTO.builder()
                        .id(spot.getId())
                        .spotNumber(spot.getSpotNumber())
                        .type(spot.getType())
                        .status(spot.getStatus())
                        .build())
                .toList();
    }

    private List<DashboardStatsDTO.DailyRevenueDTO> buildDailyRevenueLast7Days() {
        LocalDate today = LocalDate.now();
        return IntStream.rangeClosed(0, 6)
                .mapToObj(daysAgo -> today.minusDays(6L - daysAgo))
                .map(day -> {
                    LocalDateTime start = day.atStartOfDay();
                    LocalDateTime end = day.atTime(23, 59, 59);
                    Double dayRevenue = ticketRepository.calculateRevenueBetween(start, end);
                    return DashboardStatsDTO.DailyRevenueDTO.builder()
                            .date(day.toString())
                            .revenue(dayRevenue != null ? dayRevenue : 0.0)
                            .build();
                })
                .toList();
    }

    private List<DashboardStatsDTO.HourlyOccupancyDTO> buildHourlyOccupancyToday(List<Ticket> tickets, long totalSpots) {
        LocalDate today = LocalDate.now();
        return IntStream.range(0, 24)
                .mapToObj(hour -> {
                    LocalDateTime hourStart = today.atTime(hour, 0);
                    LocalDateTime hourEnd = hourStart.plusHours(1).minusSeconds(1);
                    long occupiedDuringHour = tickets.stream()
                            .filter(ticket -> overlaps(ticket, hourStart, hourEnd))
                            .count();
                    double percentage = totalSpots > 0 ? (occupiedDuringHour * 100.0) / totalSpots : 0.0;
                    return DashboardStatsDTO.HourlyOccupancyDTO.builder()
                            .hour(hour)
                            .occupancyPercentage(roundOneDecimal(percentage))
                            .build();
                })
                .toList();
    }

    private boolean overlaps(Ticket ticket, LocalDateTime hourStart, LocalDateTime hourEnd) {
        LocalDateTime entry = ticket.getEntryTime();
        LocalDateTime exit = ticket.getExitTime() != null ? ticket.getExitTime() : LocalDateTime.now();
        return !entry.isAfter(hourEnd) && !exit.isBefore(hourStart);
    }

    private Double calculateAverageParkingDuration(List<Ticket> tickets) {
        return tickets.stream()
                .filter(ticket -> ticket.getExitTime() != null)
                .mapToLong(ticket -> Duration.between(ticket.getEntryTime(), ticket.getExitTime()).toMinutes())
                .average()
                .stream()
                .map(this::roundOneDecimal)
                .findFirst()
                .orElse(0.0);
    }

    private List<DashboardStatsDTO.VehicleTypeBreakdownDTO> buildVehicleTypeBreakdown(List<Ticket> tickets) {
        Map<VehicleType, Long> counts = tickets.stream()
                .collect(Collectors.groupingBy(ticket -> ticket.getVehicle().getType(), Collectors.counting()));

        return List.of(VehicleType.BIKE, VehicleType.CAR, VehicleType.SUV, VehicleType.EV).stream()
                .map(type -> DashboardStatsDTO.VehicleTypeBreakdownDTO.builder()
                        .vehicleType(type)
                        .count(counts.getOrDefault(type, 0L))
                        .build())
                .toList();
    }

    private List<DashboardStatsDTO.ActivityFeedDTO> buildRecentActivity() {
        List<String> actions = List.of("PARK", "EXIT", "LOST_TICKET", "RESERVATION_CHECKIN");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return auditLogRepository.findTop10ByActionInOrderByCreatedAtDesc(actions).stream()
                .map(log -> DashboardStatsDTO.ActivityFeedDTO.builder()
                        .action(log.getAction())
                        .username(log.getUsername())
                        .details(log.getDetails())
                        .timestamp(log.getCreatedAt() != null ? log.getCreatedAt().format(formatter) : "")
                        .build())
                .toList();
    }

    private double roundOneDecimal(double value) {
        return Math.round(value * 10.0) / 10.0;
    }

}
