package com.ecotravel.accommodation.dto.response;

import java.time.LocalDate;

public record AvailabilityBlockResponse(
        Long id,
        LocalDate startDate,
        LocalDate endDate,
        String reason
) {
}
