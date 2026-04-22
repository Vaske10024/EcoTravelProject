package com.ecotravel.maintenance.dto.response.remote;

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
    public static RemoteUnitSummaryResponse fallback(Long unitId, String message) {
        return new RemoteUnitSummaryResponse(
                unitId,
                "N/A",
                "N/A",
                "UNKNOWN",
                BigDecimal.ZERO,
                false,
                true,
                "FALLBACK",
                message
        );
    }
}
