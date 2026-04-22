package com.ecotravel.accommodation.service.impl;

import com.ecotravel.accommodation.dto.response.integration.RemoteAvailabilityResponse;
import com.ecotravel.accommodation.dto.response.integration.RemotePricePreviewResponse;
import com.ecotravel.accommodation.dto.response.integration.RemoteUnitSummaryResponse;
import com.ecotravel.accommodation.entity.Facility;
import com.ecotravel.accommodation.entity.PriceTier;
import com.ecotravel.accommodation.entity.Unit;
import com.ecotravel.accommodation.exception.BusinessRuleException;
import com.ecotravel.accommodation.exception.ResourceNotFoundException;
import com.ecotravel.accommodation.repository.UnitRepository;
import com.ecotravel.accommodation.service.AccommodationRulesValidator;
import com.ecotravel.accommodation.service.FailureSimulationService;
import com.ecotravel.accommodation.service.IntegrationUnitService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class IntegrationUnitServiceImpl implements IntegrationUnitService {

    private final UnitRepository unitRepository;
    private final FailureSimulationService failureSimulationService;
    private final AccommodationRulesValidator rulesValidator;

    public IntegrationUnitServiceImpl(UnitRepository unitRepository,
                                      FailureSimulationService failureSimulationService,
                                      AccommodationRulesValidator rulesValidator) {
        this.unitRepository = unitRepository;
        this.failureSimulationService = failureSimulationService;
        this.rulesValidator = rulesValidator;
    }

    @Override
    public RemoteUnitSummaryResponse getUnitSummary(Long unitId) {
        failureSimulationService.throwIfFailureModeEnabled();
        Unit unit = getUnitOrThrow(unitId);
        return new RemoteUnitSummaryResponse(
                unit.getId(),
                unit.getName(),
                unit.getAddress().getCity(),
                unit.getUnitType().name(),
                unit.getBasePricePerNight(),
                true,
                false,
                "LIVE",
                "Unit summary fetched from accommodation-service"
        );
    }

    @Override
    public RemoteAvailabilityResponse checkAvailability(Long unitId, LocalDate startDate, LocalDate endDate) {
        failureSimulationService.throwIfFailureModeEnabled();
        Unit unit = getUnitOrThrow(unitId);
        validateRange(startDate, endDate);

        boolean available = unit.getAvailabilityBlocks().stream()
                .noneMatch(block -> startDate.isBefore(block.getEndDate()) && endDate.isAfter(block.getStartDate()));

        String message = available
                ? "Unit je slobodan za traženi period."
                : "Unit ima blokiran termin u traženom periodu.";

        return new RemoteAvailabilityResponse(unitId, startDate, endDate, available, false, "LIVE", message);
    }

    @Override
    public RemotePricePreviewResponse getPricePreview(Long unitId, LocalDate startDate, LocalDate endDate) {
        failureSimulationService.throwIfFailureModeEnabled();
        Unit unit = getUnitOrThrow(unitId);
        validateRange(startDate, endDate);

        long nights = ChronoUnit.DAYS.between(startDate, endDate);
        BigDecimal facilityExtra = unit.getFacilities().stream()
                .map(Facility::getExtraCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal nightlyBase = unit.getBasePricePerNight().add(facilityExtra);
        BigDecimal total = BigDecimal.ZERO;

        for (LocalDate date = startDate; date.isBefore(endDate); date = date.plusDays(1)) {
            BigDecimal multiplier = resolveMultiplier(unit, date);
            total = total.add(nightlyBase.multiply(multiplier));
        }

        return new RemotePricePreviewResponse(
                unitId,
                startDate,
                endDate,
                nights,
                nightlyBase,
                total,
                false,
                "LIVE",
                "Price preview computed in accommodation-service"
        );
    }

    private Unit getUnitOrThrow(Long unitId) {
        return unitRepository.findById(unitId)
                .orElseThrow(() -> new ResourceNotFoundException("Unit nije pronađen: " + unitId));
    }

    private void validateRange(LocalDate startDate, LocalDate endDate) {
        rulesValidator.validateStayRange(startDate, endDate, "Integracioni opseg");
    }

    private BigDecimal resolveMultiplier(Unit unit, LocalDate date) {
        List<PriceTier> matchingTiers = unit.getPriceTiers().stream()
                .filter(tier -> !date.isBefore(tier.getStartDate()) && !date.isAfter(tier.getEndDate()))
                .sorted(Comparator.comparing(PriceTier::getStartDate))
                .toList();

        if (matchingTiers.size() > 1) {
            throw new BusinessRuleException(
                    "Neispravna price tier konfiguracija. Više tier-ova pokriva datum "
                            + date + " za unit " + unit.getId()
            );
        }

        return matchingTiers.isEmpty() ? BigDecimal.ONE : matchingTiers.get(0).getMultiplier();
    }
}
