package com.example.taxifleet.service.impl;

import com.example.taxifleet.dto.request.UpdatePricingRequest;
import com.example.taxifleet.dto.response.EstimateResponse;
import com.example.taxifleet.dto.response.PricingResponse;
import com.example.taxifleet.entity.PricingSetting;
import com.example.taxifleet.entity.RideType;
import com.example.taxifleet.repository.PricingSettingRepository;
import com.example.taxifleet.service.PricingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/**
 * Grille tarifaire (ligne unique id = 1).
 * Estimation : max(base + km × prix/km + supplément aéroport, minimum),
 * arrondie à2 décimales (ariary).
 */
@Service
public class PricingServiceImpl implements PricingService {

    private final PricingSettingRepository pricingSettingRepository;

    public PricingServiceImpl(PricingSettingRepository pricingSettingRepository) {
        this.pricingSettingRepository = pricingSettingRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PricingResponse get() {
        return toResponse(findOrCreate());
    }

    @Override
    @Transactional
    public PricingResponse update(UpdatePricingRequest request) {
        PricingSetting setting = findOrCreate();
        setting.setBaseFare(request.baseFare());
        setting.setPricePerKm(request.pricePerKm());
        setting.setMinimumFare(request.minimumFare());
        setting.setAirportSurcharge(request.airportSurcharge());
        setting.setUpdatedAt(LocalDateTime.now());
        return toResponse(pricingSettingRepository.save(setting));
    }

    @Override
    @Transactional(readOnly = true)
    public EstimateResponse estimate(BigDecimal distanceKm, RideType rideType) {
        PricingSetting setting = findOrCreate();
        BigDecimal km = distanceKm != null ? distanceKm : BigDecimal.ZERO;

        BigDecimal total = setting.getBaseFare()
                .add(setting.getPricePerKm().multiply(km));
        if (rideType == RideType.TRANSFERT_AEROPORT) {
            total = total.add(setting.getAirportSurcharge());
        }
        if (total.compareTo(setting.getMinimumFare()) < 0) {
            total = setting.getMinimumFare();
        }
        total = total.setScale(2, RoundingMode.HALF_UP);

        return new EstimateResponse(
                km,
                rideType != null ? rideType.name() : null,
                total);
    }

    private PricingSetting findOrCreate() {
        return pricingSettingRepository.findById(PricingSetting.SINGLETON_ID)
                .orElseGet(() -> pricingSettingRepository.save(new PricingSetting()));
    }

    private PricingResponse toResponse(PricingSetting setting) {
        return new PricingResponse(
                setting.getBaseFare(),
                setting.getPricePerKm(),
                setting.getMinimumFare(),
                setting.getAirportSurcharge(),
                setting.getUpdatedAt());
    }
}
