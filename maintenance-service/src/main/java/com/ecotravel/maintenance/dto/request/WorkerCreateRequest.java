package com.ecotravel.maintenance.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Zahtev za kreiranje radnika")
public record WorkerCreateRequest(
        @NotBlank
        @Size(max = 80)
        @Schema(example = "Marko")
        String firstName,

        @NotBlank
        @Size(max = 80)
        @Schema(example = "Marković")
        String lastName,

        @NotBlank
        @Size(max = 100)
        @Schema(example = "Električar")
        String speciality
) {
}
