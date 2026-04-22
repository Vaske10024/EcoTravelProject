package com.ecotravel.accommodation.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PriceTierResponse(
        Long id,
        String name,
        BigDecimal multiplier,
        LocalDate startDate,
        LocalDate endDate
) {
}
