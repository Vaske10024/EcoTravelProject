package com.ecotravel.accommodation.dto.response.integration;

import java.math.BigDecimal;

public record RemoteUnitSummaryResponse(
        Long unitId,
        String unitName,
        String city,
        String unitType,
        BigDecimal basePricePerNight,
        boolean exists,
        boolean fallback,
        String source,
        String message
) {
}
