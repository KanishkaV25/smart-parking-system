package com.kanishka.parking.service;

import com.kanishka.parking.dto.PricingConfigDTO;
import com.kanishka.parking.exception.ResourceNotFoundException;
import com.kanishka.parking.model.PricingConfig;
import com.kanishka.parking.model.Ticket;
import com.kanishka.parking.model.VehicleType;
import com.kanishka.parking.repository.PricingConfigRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PricingService {

    private final PricingConfigRepository pricingConfigRepository;

    public List<PricingConfigDTO> getPricingConfigs() {
        return pricingConfigRepository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    public PricingConfigDTO updatePricingConfig(VehicleType vehicleType, PricingConfigDTO request) {
        PricingConfig config = getConfig(vehicleType);
        config.setHourlyRate(request.getHourlyRate());
        config.setGracePeriodMinutes(request.getGracePeriodMinutes());
        config.setDailyMaxCharge(request.getDailyMaxCharge());
        config.setPeakMultiplier(request.getPeakMultiplier());
        config.setMorningPeakStartHour(request.getMorningPeakStartHour());
        config.setMorningPeakEndHour(request.getMorningPeakEndHour());
        config.setEveningPeakStartHour(request.getEveningPeakStartHour());
        config.setEveningPeakEndHour(request.getEveningPeakEndHour());
        config.setLostTicketFee(request.getLostTicketFee());
        return toDTO(pricingConfigRepository.save(config));
    }

    public void applyParkingFee(Ticket ticket, LocalDateTime exitTime) {
        PricingConfig config = getConfig(ticket.getVehicle().getType());
        long totalMinutes = Math.max(0, Duration.between(ticket.getEntryTime(), exitTime).toMinutes());
        boolean graceApplied = totalMinutes <= config.getGracePeriodMinutes();

        if (graceApplied) {
            applyBreakdown(ticket, config, totalMinutes, 0L, 0.0, 0, 0.0, 0.0, false, false);
            return;
        }

        long billableHours = (long) Math.ceil(totalMinutes / 60.0);
        int peakHours = countPeakHours(ticket.getEntryTime(), billableHours, config);
        double baseAmount = billableHours * config.getHourlyRate();
        double peakSurcharge = peakHours * config.getHourlyRate() * (config.getPeakMultiplier() - 1);
        double subtotal = baseAmount + peakSurcharge;
        double cap = calculateCap(totalMinutes, config.getDailyMaxCharge());
        boolean dailyMaxApplied = subtotal > cap;
        double finalAmount = dailyMaxApplied ? cap : subtotal;

        applyBreakdown(ticket, config, totalMinutes, billableHours, baseAmount, peakHours,
                peakSurcharge, finalAmount, dailyMaxApplied, false);
    }

    public void applyLostTicketFee(Ticket ticket) {
        PricingConfig config = getConfig(ticket.getVehicle().getType());
        ticket.setHourlyRate(config.getHourlyRate());
        ticket.setGracePeriodMinutes(config.getGracePeriodMinutes());
        ticket.setGracePeriodApplied(false);
        ticket.setTotalMinutes(null);
        ticket.setBillableHours(null);
        ticket.setBaseAmount(null);
        ticket.setPeakHours(0);
        ticket.setPeakMultiplier(config.getPeakMultiplier());
        ticket.setPeakSurcharge(0.0);
        ticket.setSubtotal(config.getLostTicketFee());
        ticket.setDailyMaxCharge(config.getDailyMaxCharge());
        ticket.setDailyMaxApplied(false);
        ticket.setLostTicketApplied(true);
        ticket.setLostTicketFee(config.getLostTicketFee());
        ticket.setFee(config.getLostTicketFee());
    }

    private PricingConfig getConfig(VehicleType vehicleType) {
        return pricingConfigRepository.findByVehicleType(vehicleType)
                .orElseThrow(() -> new ResourceNotFoundException("Pricing config not found for " + vehicleType));
    }

    private PricingConfigDTO toDTO(PricingConfig config) {
        return PricingConfigDTO.builder()
                .id(config.getId())
                .vehicleType(config.getVehicleType())
                .hourlyRate(config.getHourlyRate())
                .gracePeriodMinutes(config.getGracePeriodMinutes())
                .dailyMaxCharge(config.getDailyMaxCharge())
                .peakMultiplier(config.getPeakMultiplier())
                .morningPeakStartHour(config.getMorningPeakStartHour())
                .morningPeakEndHour(config.getMorningPeakEndHour())
                .eveningPeakStartHour(config.getEveningPeakStartHour())
                .eveningPeakEndHour(config.getEveningPeakEndHour())
                .lostTicketFee(config.getLostTicketFee())
                .build();
    }

    private int countPeakHours(LocalDateTime entryTime, long billableHours, PricingConfig config) {
        int peakHours = 0;
        for (int i = 0; i < billableHours; i++) {
            LocalDateTime hourStart = entryTime.plusHours(i);
            int hour = hourStart.getHour();
            if (isPeakHour(hour, config)) {
                peakHours++;
            }
        }
        return peakHours;
    }

    private boolean isPeakHour(int hour, PricingConfig config) {
        return isWithinWindow(hour, config.getMorningPeakStartHour(), config.getMorningPeakEndHour())
                || isWithinWindow(hour, config.getEveningPeakStartHour(), config.getEveningPeakEndHour());
    }

    private boolean isWithinWindow(int hour, int startInclusive, int endExclusive) {
        return hour >= startInclusive && hour < endExclusive;
    }

    private double calculateCap(long totalMinutes, double dailyMaxCharge) {
        long days = Math.max(1, (long) Math.ceil(totalMinutes / 1440.0));
        return days * dailyMaxCharge;
    }

    private void applyBreakdown(
            Ticket ticket,
            PricingConfig config,
            long totalMinutes,
            long billableHours,
            double baseAmount,
            int peakHours,
            double peakSurcharge,
            double finalAmount,
            boolean dailyMaxApplied,
            boolean lostTicketApplied
    ) {
        double subtotal = baseAmount + peakSurcharge;
        ticket.setHourlyRate(config.getHourlyRate());
        ticket.setGracePeriodMinutes(config.getGracePeriodMinutes());
        ticket.setGracePeriodApplied(billableHours == 0);
        ticket.setTotalMinutes(totalMinutes);
        ticket.setBillableHours(billableHours);
        ticket.setBaseAmount(baseAmount);
        ticket.setPeakHours(peakHours);
        ticket.setPeakMultiplier(config.getPeakMultiplier());
        ticket.setPeakSurcharge(peakSurcharge);
        ticket.setSubtotal(subtotal);
        ticket.setDailyMaxCharge(config.getDailyMaxCharge());
        ticket.setDailyMaxApplied(dailyMaxApplied);
        ticket.setLostTicketApplied(lostTicketApplied);
        ticket.setLostTicketFee(config.getLostTicketFee());
        ticket.setFee(finalAmount);
    }
}
