package com.ecotravel.accommodation.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Adresa smeštajne jedinice")
public record AddressRequest(
        @NotBlank
        @Size(max = 100)
        @Schema(example = "Zlatibor")
        String city,

        @NotBlank
        @Size(max = 20)
        @Schema(example = "31315")
        String zipCode,

        @NotBlank
        @Size(max = 150)
        @Schema(example = "Planinska 12")
        String streetAddress
) {
}
