package org.example.bookingservice.dto.response;

import java.time.LocalDate;

public record RemoteAvailabilityResponse(
        Long unitId,
        LocalDate startDate,
        LocalDate endDate,
        boolean available,
        boolean fallback,
        String source,
        String message
) {
}