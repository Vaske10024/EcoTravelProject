package com.ecotravel.accommodation.mapper;

import com.ecotravel.accommodation.dto.request.AddressRequest;
import com.ecotravel.accommodation.dto.request.PriceTierRequest;
import com.ecotravel.accommodation.dto.response.*;
import com.ecotravel.accommodation.entity.*;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public final class AccommodationMapper {

    private AccommodationMapper() {
    }

    public static Address toAddress(AddressRequest request) {
        return new Address(request.city(), request.zipCode(), request.streetAddress());
    }

    public static PriceTier toPriceTier(PriceTierRequest request, Unit unit) {
        return new PriceTier(
                request.name(),
                request.multiplier(),
                request.startDate(),
                request.endDate(),
                unit
        );
    }

    public static FacilityResponse toFacilityResponse(Facility facility) {
        return new FacilityResponse(facility.getId(), facility.getName(), facility.getExtraCost());
    }

    public static AddressResponse toAddressResponse(Address address) {
        return new AddressResponse(address.getId(), address.getCity(), address.getZipCode(), address.getStreetAddress());
    }

    public static PriceTierResponse toPriceTierResponse(PriceTier priceTier) {
        return new PriceTierResponse(
                priceTier.getId(),
                priceTier.getName(),
                priceTier.getMultiplier(),
                priceTier.getStartDate(),
                priceTier.getEndDate()
        );
    }

    public static AvailabilityBlockResponse toAvailabilityBlockResponse(AvailabilityCalendar block) {
        return new AvailabilityBlockResponse(
                block.getId(),
                block.getStartDate(),
                block.getEndDate(),
                block.getReason()
        );
    }

    public static UnitResponse toUnitResponse(Unit unit) {
        Set<FacilityResponse> facilities = unit.getFacilities().stream()
                .map(AccommodationMapper::toFacilityResponse)
                .collect(Collectors.toSet());

        List<PriceTierResponse> priceTiers = unit.getPriceTiers().stream()
                .sorted(Comparator.comparing(PriceTier::getStartDate))
                .map(AccommodationMapper::toPriceTierResponse)
                .toList();

        List<AvailabilityBlockResponse> blocks = unit.getAvailabilityBlocks().stream()
                .sorted(Comparator.comparing(AvailabilityCalendar::getStartDate))
                .map(AccommodationMapper::toAvailabilityBlockResponse)
                .toList();

        return new UnitResponse(
                unit.getId(),
                unit.getName(),
                unit.getUnitType(),
                unit.getBasePricePerNight(),
                toAddressResponse(unit.getAddress()),
                facilities,
                priceTiers,
                blocks
        );
    }
}
