package com.ecotravel.maintenance.dto.request;

import com.ecotravel.maintenance.entity.WorkOrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Zahtev za promenu statusa naloga")
public record WorkOrderStatusUpdateRequest(
        @NotNull
        @Schema(example = "IN_PROGRESS")
        WorkOrderStatus status
) {
}
