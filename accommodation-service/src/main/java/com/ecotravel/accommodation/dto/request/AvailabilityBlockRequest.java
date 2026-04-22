package com.ecotravel.accommodation.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Schema(description = "Zahtev za blokiranje termina")
public record AvailabilityBlockRequest(
        @NotNull
        @Schema(example = "2026-08-10")
        LocalDate startDate,

        @NotNull
        @Schema(example = "2026-08-15")
        LocalDate endDate,

        @NotBlank
        @Size(max = 255)
        @Schema(example = "Regular maintenance")
        String reason
) {
}
