package com.kanishka.parking.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "tickets",
       indexes = {
           @Index(name = "idx_ticket_active", columnList = "active"),
           @Index(name = "idx_ticket_exit_time", columnList = "exitTime"),
           @Index(name = "idx_ticket_vehicle", columnList = "vehicle_id"),
           @Index(name = "idx_ticket_spot", columnList = "spot_id")
       })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ticket extends BaseEntity {

    @ManyToOne
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne
    @JoinColumn(name = "spot_id", nullable = false)
    private ParkingSpot spot;

    @Column(nullable = false)
    private LocalDateTime entryTime;

    private LocalDateTime exitTime;

    private Double fee;

    private Double hourlyRate;

    private Integer gracePeriodMinutes;

    private Boolean gracePeriodApplied;

    private Long totalMinutes;

    private Long billableHours;

    private Double baseAmount;

    private Integer peakHours;

    private Double peakMultiplier;

    private Double peakSurcharge;

    private Double subtotal;

    private Double dailyMaxCharge;

    private Boolean dailyMaxApplied;

    private Boolean lostTicketApplied;

    private Double lostTicketFee;

    private boolean active;
}
