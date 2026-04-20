package com.kanishka.parking.mapper;

import com.kanishka.parking.dto.DashboardStatsDTO;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DashboardMapper {

    public DashboardStatsDTO toDTO(
            long total,
            long available,
            long occupied,
            double revenue,
            long activeTickets,
            List<DashboardStatsDTO.DailyRevenueDTO> dailyRevenueLast7Days,
            List<DashboardStatsDTO.HourlyOccupancyDTO> occupancyByHourToday,
            List<DashboardStatsDTO.PeakUsageHourDTO> peakUsageHours,
            Double averageParkingDurationMinutes,
            List<DashboardStatsDTO.VehicleTypeBreakdownDTO> vehicleTypeBreakdown,
            List<DashboardStatsDTO.ActivityFeedDTO> recentActivity
    ) {
        return DashboardStatsDTO.builder()
                .totalSpots(total)
                .availableSpots(available)
                .occupiedSpots(occupied)
                .totalRevenueToday(revenue)
                .activeTickets(activeTickets)
                .dailyRevenueLast7Days(dailyRevenueLast7Days)
                .occupancyByHourToday(occupancyByHourToday)
                .peakUsageHours(peakUsageHours)
                .averageParkingDurationMinutes(averageParkingDurationMinutes)
                .vehicleTypeBreakdown(vehicleTypeBreakdown)
                .recentActivity(recentActivity)
                .build();
    }
}
