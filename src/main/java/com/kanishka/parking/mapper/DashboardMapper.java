package com.kanishka.parking.mapper;

import com.kanishka.parking.dto.DashboardStatsDTO;
import org.springframework.stereotype.Component;

@Component
public class DashboardMapper {

    public DashboardStatsDTO toDTO(long total, long available, long occupied, double revenue, long activeTickets) {
        return DashboardStatsDTO.builder()
                .totalSpots(total)
                .availableSpots(available)
                .occupiedSpots(occupied)
                .totalRevenueToday(revenue)
                .activeTickets(activeTickets)
                .build();
    }
}
