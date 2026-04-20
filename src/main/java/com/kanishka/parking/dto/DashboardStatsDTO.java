package com.kanishka.parking.dto;

import com.kanishka.parking.model.VehicleType;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class DashboardStatsDTO {
    private long totalSpots;
    private long availableSpots;
    private long occupiedSpots;
    private double totalRevenueToday;
    private long activeTickets;
    private List<DailyRevenueDTO> dailyRevenueLast7Days;
    private List<HourlyOccupancyDTO> occupancyByHourToday;
    private List<PeakUsageHourDTO> peakUsageHours;
    private Double averageParkingDurationMinutes;
    private List<VehicleTypeBreakdownDTO> vehicleTypeBreakdown;
    private List<ActivityFeedDTO> recentActivity;

    @Data
    @Builder
    public static class DailyRevenueDTO {
        private String date;
        private Double revenue;
    }

    @Data
    @Builder
    public static class HourlyOccupancyDTO {
        private Integer hour;
        private Double occupancyPercentage;
    }

    @Data
    @Builder
    public static class PeakUsageHourDTO {
        private Integer hour;
        private Double occupancyPercentage;
    }

    @Data
    @Builder
    public static class VehicleTypeBreakdownDTO {
        private VehicleType vehicleType;
        private Long count;
    }

    @Data
    @Builder
    public static class ActivityFeedDTO {
        private String action;
        private String username;
        private String details;
        private String timestamp;
    }
}
