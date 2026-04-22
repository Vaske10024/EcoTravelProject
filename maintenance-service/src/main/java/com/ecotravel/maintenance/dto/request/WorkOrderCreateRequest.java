package com.ecotravel.maintenance.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Schema(description = "Zahtev za kreiranje radnog naloga")
public record WorkOrderCreateRequest(
        @NotNull
        @Schema(example = "1")
        Long unitId,

        @NotNull
        @Schema(example = "1")
        Long workerId,

        @NotNull
        @Schema(example = "1")
        Long taskId,

        @NotNull
        @FutureOrPresent
        @Schema(example = "2026-08-12T09:00:00")
        LocalDateTime scheduledFor,

        @NotBlank
        @Schema(example = "Hitna intervencija zbog kvara klime")
        String notes
) {
}
