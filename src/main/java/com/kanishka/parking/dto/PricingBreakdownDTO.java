package com.kanishka.parking.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PricingBreakdownDTO {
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
    private Double finalAmount;
}
