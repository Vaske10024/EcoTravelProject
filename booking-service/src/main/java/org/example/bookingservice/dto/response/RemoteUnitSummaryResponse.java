package org.example.bookingservice.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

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