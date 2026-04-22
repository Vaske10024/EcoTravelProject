package com.ecotravel.accommodation.service.impl;

import com.ecotravel.accommodation.dto.request.*;
import com.ecotravel.accommodation.dto.response.AvailabilityBlockResponse;
import com.ecotravel.accommodation.dto.response.PriceEstimateResponse;
import com.ecotravel.accommodation.dto.response.UnitResponse;
import com.ecotravel.accommodation.entity.*;
import com.ecotravel.accommodation.exception.BusinessRuleException;
import com.ecotravel.accommodation.exception.ResourceNotFoundException;
import com.ecotravel.accommodation.mapper.AccommodationMapper;
import com.ecotravel.accommodation.repository.FacilityRepository;
import com.ecotravel.accommodation.repository.UnitRepository;
import com.ecotravel.accommodation.service.AccommodationRulesValidator;
import com.ecotravel.accommodation.service.UnitService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UnitServiceImpl implements UnitService {

    private final UnitRepository unitRepository;
    private final FacilityRepository facilityRepository;
    private final AccommodationRulesValidator rulesValidator;

    public UnitServiceImpl(UnitRepository unitRepository,
                           FacilityRepository facilityRepository,
                           AccommodationRulesValidator rulesValidator) {
        this.unitRepository = unitRepository;
        this.facilityRepository = facilityRepository;
        this.rulesValidator = rulesValidator;
    }

    @Override
    public UnitResponse create(UnitCreateRequest request) {
        validateDateRanges(request.priceTiers());

        Unit unit = new Unit(
                request.name(),
                request.unitType(),
                request.basePricePerNight(),
                AccommodationMapper.toAddress(request.address())
        );

        if (request.priceTiers() != null) {
            request.priceTiers().forEach(priceTierRequest -> unit.addPriceTier(AccommodationMapper.toPriceTier(priceTierRequest, unit)));
        }

        return AccommodationMapper.toUnitResponse(unitRepository.save(unit));
    }

    @Override
    @Transactional(readOnly = true)
    public UnitResponse findById(Long id) {
        return AccommodationMapper.toUnitResponse(getUnitOrThrow(id));
    }

    @Override
    public UnitResponse update(Long id, UnitUpdateRequest request) {
        validateDateRanges(request.priceTiers());

        Unit unit = getUnitOrThrow(id);
        unit.setName(request.name());
        unit.setUnitType(request.unitType());
        unit.setBasePricePerNight(request.basePricePerNight());

        applyAddress(unit, request.address());

        unit.clearPriceTiers();
        if (request.priceTiers() != null) {
            request.priceTiers().forEach(priceTierRequest ->
                    unit.addPriceTier(AccommodationMapper.toPriceTier(priceTierRequest, unit)));
        }

        return AccommodationMapper.toUnitResponse(unitRepository.save(unit));
    }

    @Override
    public void delete(Long id) {
        Unit unit = getUnitOrThrow(id);
        unitRepository.delete(unit);
    }
    private void applyAddress(Unit unit, AddressRequest request) {
        if (unit.getAddress() == null) {
            unit.setAddress(AccommodationMapper.toAddress(request));
            return;
        }

        unit.getAddress().setCity(request.city());
        unit.getAddress().setZipCode(request.zipCode());
        unit.getAddress().setStreetAddress(request.streetAddress());
    }
    @Override
    @Transactional(readOnly = true)
    public List<UnitResponse> search(String city, String type, BigDecimal maxPrice, LocalDate availableFrom, LocalDate availableTo) {
        UnitType parsedType = null;
        if (type != null && !type.isBlank()) {
            try {
                parsedType = UnitType.valueOf(type.trim().toUpperCase());
            } catch (IllegalArgumentException ex) {
                throw new BusinessRuleException("Nepoznat unitType: " + type);
            }
        }

        UnitType finalParsedType = parsedType;
        return unitRepository.findAll().stream()
                .filter(unit -> city == null || city.isBlank() ||
                        unit.getAddress().getCity().equalsIgnoreCase(city))
                .filter(unit -> finalParsedType == null || unit.getUnitType() == finalParsedType)
                .filter(unit -> maxPrice == null || unit.getBasePricePerNight().compareTo(maxPrice) <= 0)
                .filter(unit -> availableFrom == null || availableTo == null || isAvailable(unit, availableFrom, availableTo))
                .map(AccommodationMapper::toUnitResponse)
                .toList();
    }

    @Override
    public UnitResponse addFacility(Long unitId, Long facilityId) {
        Unit unit = getUnitOrThrow(unitId);
        Facility facility = facilityRepository.findById(facilityId)
                .orElseThrow(() -> new ResourceNotFoundException("Facility nije pronađen: " + facilityId));

        boolean alreadyAdded = unit.getFacilities().stream()
                .anyMatch(existing -> existing.getId().equals(facilityId));

        if (alreadyAdded) {
            throw new BusinessRuleException("Facility je već dodat ovoj jedinici.");
        }

        unit.getFacilities().add(facility);
        return AccommodationMapper.toUnitResponse(unitRepository.save(unit));
    }

    @Override
    public AvailabilityBlockResponse addAvailabilityBlock(Long unitId, AvailabilityBlockRequest request) {
        Unit unit = getUnitOrThrow(unitId);

        rulesValidator.validateAvailabilityBlock(unit, request.startDate(), request.endDate());

        AvailabilityCalendar block = new AvailabilityCalendar(
                request.startDate(),
                request.endDate(),
                request.reason(),
                unit
        );

        unit.addAvailabilityBlock(block);
        Unit savedUnit = unitRepository.save(unit);

        AvailabilityCalendar savedBlock = savedUnit.getAvailabilityBlocks().stream()
                .max(Comparator.comparing(AvailabilityCalendar::getId))
                .orElse(block);

        return AccommodationMapper.toAvailabilityBlockResponse(savedBlock);
    }

    @Override
    @Transactional(readOnly = true)
    public PriceEstimateResponse estimatePrice(Long unitId, LocalDate startDate, LocalDate endDate) {
        Unit unit = getUnitOrThrow(unitId);

        if (startDate == null || endDate == null) {
            throw new BusinessRuleException("Početni i krajnji datum su obavezni.");
        }
        if (!startDate.isBefore(endDate)) {
            throw new BusinessRuleException("Početni datum mora biti pre krajnjeg datuma.");
        }
        if (!isAvailable(unit, startDate, endDate)) {
            throw new BusinessRuleException("Jedinica nije dostupna u traženom periodu.");
        }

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

        return new PriceEstimateResponse(unitId, nights, nightlyBase, total);
    }

    private Unit getUnitOrThrow(Long id) {
        return unitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Unit nije pronađen: " + id));
    }

    private void validateDateRanges(List<PriceTierRequest> priceTiers) {
        rulesValidator.validatePriceTierRequests(priceTiers);
    }

    private boolean isAvailable(Unit unit, LocalDate from, LocalDate to) {
        if (!from.isBefore(to)) {
            throw new BusinessRuleException("Opseg datuma nije validan.");
        }

        return unit.getAvailabilityBlocks().stream()
                .noneMatch(block -> datesOverlap(from, to, block.getStartDate(), block.getEndDate()));
    }

    private boolean datesOverlap(LocalDate from1, LocalDate to1, LocalDate from2, LocalDate to2) {
        return from1.isBefore(to2) && to1.isAfter(from2);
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
