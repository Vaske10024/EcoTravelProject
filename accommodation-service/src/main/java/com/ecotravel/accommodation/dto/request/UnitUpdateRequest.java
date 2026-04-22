package com.ecotravel.accommodation.dto.request;

import com.ecotravel.accommodation.entity.UnitType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "Zahtev za izmenu smeštajne jedinice")
public record UnitUpdateRequest(
        @NotBlank
        @Size(max = 120)
        @Schema(example = "Eco Cabin Tara Deluxe")
        String name,

        @NotNull
        @Schema(example = "CABIN")
        UnitType unitType,

        @NotNull
        @DecimalMin(value = "1.00")
        @Schema(example = "95.00")
        BigDecimal basePricePerNight,

        @NotNull
        @Valid
        AddressRequest address,

        @Valid
        List<PriceTierRequest> priceTiers
) {
}
