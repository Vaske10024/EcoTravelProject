package org.example.bookingservice.dto.response;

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
}