package com.ecotravel.accommodation.dto.response;

import com.ecotravel.accommodation.entity.UnitType;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

public record UnitResponse(
        Long id,
        String name,
        UnitType unitType,
        BigDecimal basePricePerNight,
        AddressResponse address,
        Set<FacilityResponse> facilities,
        List<PriceTierResponse> priceTiers,
        List<AvailabilityBlockResponse> availabilityBlocks
) {
}
