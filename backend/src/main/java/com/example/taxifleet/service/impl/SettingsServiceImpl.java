package com.example.taxifleet.service.impl;

import com.example.taxifleet.dto.request.ScoringSettingUpdateRequest;
import com.example.taxifleet.dto.request.UpdateFinanceSettingRequest;
import com.example.taxifleet.dto.request.UpdatePricingRequest;
import com.example.taxifleet.dto.response.FinanceSettingResponse;
import com.example.taxifleet.dto.response.PricingResponse;
import com.example.taxifleet.dto.response.ScoringSettingResponse;
import com.example.taxifleet.entity.CommissionType;
import com.example.taxifleet.entity.FinanceSetting;
import com.example.taxifleet.entity.PricingSetting;
import com.example.taxifleet.entity.ScoringSetting;
import com.example.taxifleet.entity.User;
import com.example.taxifleet.exception.BusinessException;
import com.example.taxifleet.mapper.SettingsMapper;
import com.example.taxifleet.repository.FinanceSettingRepository;
import com.example.taxifleet.repository.PricingSettingRepository;
import com.example.taxifleet.repository.ScoringSettingRepository;
import com.example.taxifleet.repository.UserRepository;
import com.example.taxifleet.service.SettingsService;
import com.example.taxifleet.util.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SettingsServiceImpl implements SettingsService {

    /** Tolérance d'arrondi pour la validation « somme des poids = 1 ». */
    private static final BigDecimal ONE = BigDecimal.ONE;
    private static final BigDecimal TOLERANCE = new BigDecimal("0.0001");

    private final ScoringSettingRepository scoringSettingRepository;
    private final FinanceSettingRepository financeSettingRepository;
    private final PricingSettingRepository pricingSettingRepository;
    private final UserRepository userRepository;

    public SettingsServiceImpl(ScoringSettingRepository scoringSettingRepository,
                               FinanceSettingRepository financeSettingRepository,
                               PricingSettingRepository pricingSettingRepository,
                               UserRepository userRepository) {
        this.scoringSettingRepository = scoringSettingRepository;
        this.financeSettingRepository = financeSettingRepository;
        this.pricingSettingRepository = pricingSettingRepository;
        this.userRepository = userRepository;
    }

    // --- Poids de l'algorithme ---------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<ScoringSettingResponse> getScoringSettings() {
        return scoringSettingRepository.findAll().stream()
                .map(SettingsMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public List<ScoringSettingResponse> updateScoringSettings(ScoringSettingUpdateRequest request) {
        List<ScoringSetting> settings = scoringSettingRepository.findAll();

        Map<String, ScoringSetting> byCode = new HashMap<>();
        for (ScoringSetting setting : settings) {
            byCode.put(setting.getCode(), setting);
        }

        // 1. Tous les poids fournis doivent désigner des critères connus
        Map<String, BigDecimal> provided = new HashMap<>();
        for (ScoringSettingUpdateRequest.WeightItem item : request.weights()) {
            if (!byCode.containsKey(item.code())) {
                throw new BusinessException("Critère inconnu : " + item.code());
            }
            provided.put(item.code(), item.weight());
        }

        // 2. Tous les critères existants doivent être fournis
        if (provided.size() != byCode.size()) {
            throw new BusinessException(
                    "Tous les critères doivent être fournis (" + byCode.size() + " attendus)");
        }

        // 3. La somme des poids doit rester égale à 1
        BigDecimal sum = provided.values().stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (sum.subtract(ONE).abs().compareTo(TOLERANCE) > 0) {
            throw new BusinessException(
                    "La somme des poids doit être égale à 1 (somme actuelle : " + sum + ")");
        }

        // 4. Enregistrement avec l'auteur (journal updated_by)
        User author = currentUser();
        for (ScoringSetting setting : settings) {
            setting.setWeight(provided.get(setting.getCode()));
            setting.setUpdatedBy(author);
        }
        scoringSettingRepository.saveAll(settings);

        return settings.stream().map(SettingsMapper::toResponse).toList();
    }

    // --- Paramètres financiers ----------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public FinanceSettingResponse getFinanceSettings() {
        return SettingsMapper.toResponse(findOrFallback());
    }

    @Override
    @Transactional
    public FinanceSettingResponse updateFinanceSettings(UpdateFinanceSettingRequest request) {
        if (request.commissionType() == CommissionType.PERCENTAGE
                && request.commissionValue().compareTo(new BigDecimal("100")) > 0) {
            throw new BusinessException("Un pourcentage de commission ne peut pas dépasser 100");
        }

        FinanceSetting settings = findOrFallback();
        settings.setCommissionType(request.commissionType());
        settings.setCommissionValue(request.commissionValue());
        if (request.currency() != null && !request.currency().isBlank()) {
            settings.setCurrency(request.currency());
        }
        if (request.timezone() != null && !request.timezone().isBlank()) {
            settings.setTimezone(request.timezone());
        }
        settings.setUpdatedBy(currentUser());

        FinanceSetting saved = financeSettingRepository.save(settings);
        return SettingsMapper.toResponse(saved);
    }

    // --- Utilitaires -------------------------------------------------------

    /** Ligne unique en base, ou valeurs par défaut si absente. */
    private FinanceSetting findOrFallback() {
        return financeSettingRepository.findById(FinanceSetting.SINGLETON_ID)
                .orElseGet(FinanceSetting::new);
    }

    private User currentUser() {
        return userRepository.findByUsername(CurrentUser.username())
                .orElseThrow(() -> new BusinessException("Utilisateur connecté introuvable"));
    }

    // --- Grille tarifaire ---------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public PricingResponse getPricingSettings() {
        return toPricingResponse(findPricing());
    }

    @Override
    @Transactional
    public PricingResponse updatePricingSettings(UpdatePricingRequest request) {
        PricingSetting setting = findPricing();
        setting.setBaseFare(request.baseFare());
        setting.setPricePerKm(request.pricePerKm());
        setting.setMinimumFare(request.minimumFare());
        setting.setAirportSurcharge(request.airportSurcharge());
        setting.setUpdatedAt(java.time.LocalDateTime.now());
        return toPricingResponse(pricingSettingRepository.save(setting));
    }

    private PricingSetting findPricing() {
        return pricingSettingRepository.findById(PricingSetting.SINGLETON_ID)
                .orElseGet(() -> pricingSettingRepository.save(new PricingSetting()));
    }

    private PricingResponse toPricingResponse(PricingSetting setting) {
        return new PricingResponse(
                setting.getBaseFare(),
                setting.getPricePerKm(),
                setting.getMinimumFare(),
                setting.getAirportSurcharge(),
                setting.getUpdatedAt());
    }
}
