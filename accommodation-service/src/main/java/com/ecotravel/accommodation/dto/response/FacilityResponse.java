package com.ecotravel.accommodation.dto.response;

import java.math.BigDecimal;

public record FacilityResponse(
        Long id,
        String name,
        BigDecimal extraCost
) {
}
