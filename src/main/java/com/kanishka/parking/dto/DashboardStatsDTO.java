package com.kanishka.parking.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DashboardStatsDTO {
    private long totalSpots;
    private long availableSpots;
    private long occupiedSpots;
    private double totalRevenueToday;
    private long activeTickets;
}
