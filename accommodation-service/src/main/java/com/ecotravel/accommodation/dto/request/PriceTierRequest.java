package com.ecotravel.accommodation.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Sezonska cena za jedinicu")
public record PriceTierRequest(
        @NotBlank
        @Size(max = 100)
        @Schema(example = "Jul")
        String name,

        @NotNull
        @DecimalMin(value = "0.10")
        @Schema(example = "1.50")
        BigDecimal multiplier,

        @NotNull
        @Schema(example = "2026-07-01")
        LocalDate startDate,

        @NotNull
        @Schema(example = "2026-07-31")
        LocalDate endDate
) {
}
