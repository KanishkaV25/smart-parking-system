package com.kanishka.parking.controller;

import com.kanishka.parking.dto.PricingConfigDTO;
import com.kanishka.parking.model.VehicleType;
import com.kanishka.parking.service.PricingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/pricing")
@RequiredArgsConstructor
public class PricingConfigController {

    private final PricingService pricingService;

    @GetMapping
    public ResponseEntity<List<PricingConfigDTO>> getPricingConfigs() {
        return ResponseEntity.ok(pricingService.getPricingConfigs());
    }

    @PutMapping("/{vehicleType}")
    public ResponseEntity<PricingConfigDTO> updatePricingConfig(
            @PathVariable VehicleType vehicleType,
            @Valid @RequestBody PricingConfigDTO request
    ) {
        return ResponseEntity.ok(pricingService.updatePricingConfig(vehicleType, request));
    }
}
