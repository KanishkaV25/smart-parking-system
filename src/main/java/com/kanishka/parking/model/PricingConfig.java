package com.kanishka.parking.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "pricing_configs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PricingConfig extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true)
    private VehicleType vehicleType;

    @Column(nullable = false)
    private Double hourlyRate;

    @Column(nullable = false)
    private Integer gracePeriodMinutes;

    @Column(nullable = false)
    private Double dailyMaxCharge;

    @Column(nullable = false)
    private Double peakMultiplier;

    @Column(nullable = false)
    private Integer morningPeakStartHour;

    @Column(nullable = false)
    private Integer morningPeakEndHour;

    @Column(nullable = false)
    private Integer eveningPeakStartHour;

    @Column(nullable = false)
    private Integer eveningPeakEndHour;

    @Column(nullable = false)
    private Double lostTicketFee;
}
