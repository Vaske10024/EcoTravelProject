package com.ecotravel.accommodation.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(description = "Zahtev za kreiranje sadržaja")
public record FacilityCreateRequest(
        @NotBlank
        @Size(max = 100)
        @Schema(example = "Private pool")
        String name,

        @NotNull
        @DecimalMin(value = "0.00")
        @Schema(example = "20.00")
        BigDecimal extraCost
) {
}
