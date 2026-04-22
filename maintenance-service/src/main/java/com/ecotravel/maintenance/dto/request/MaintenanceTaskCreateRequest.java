package com.ecotravel.maintenance.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Zahtev za kreiranje maintenance zadatka")
public record MaintenanceTaskCreateRequest(
        @NotBlank
        @Size(max = 120)
        @Schema(example = "Generalno čišćenje")
        String taskName,

        @NotNull
        @Min(1)
        @Schema(example = "3")
        Integer estimatedDurationHours
) {
}
