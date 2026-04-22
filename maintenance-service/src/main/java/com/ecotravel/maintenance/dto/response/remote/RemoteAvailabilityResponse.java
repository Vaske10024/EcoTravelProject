package com.ecotravel.maintenance.dto.response.remote;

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
    public static RemoteAvailabilityResponse fallback(Long unitId, LocalDate startDate, LocalDate endDate, String message) {
        return new RemoteAvailabilityResponse(unitId, startDate, endDate, true, true, "FALLBACK", message);
    }
}
