package com.ecotravel.maintenance.dto.response.remote;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RemotePricePreviewResponse(
        Long unitId,
        LocalDate startDate,
        LocalDate endDate,
        Long nights,
        BigDecimal nightlyBase,
        BigDecimal total,
        boolean fallback,
        String source,
        String message
) {
    public static RemotePricePreviewResponse fallback(Long unitId, LocalDate startDate, LocalDate endDate, String message) {
        return new RemotePricePreviewResponse(
                unitId,
                startDate,
                endDate,
                0L,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                true,
                "FALLBACK",
                message
        );
    }
}
