package com.ecotravel.accommodation.dto.response;

import java.math.BigDecimal;

public record PriceEstimateResponse(
        Long unitId,
        long nights,
        BigDecimal nightlyBaseWithFacilities,
        BigDecimal totalPrice
) {
}
