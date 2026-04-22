package com.ecotravel.maintenance.dto.response;

public record MaintenanceTaskResponse(
        Long id,
        String taskName,
        Integer estimatedDurationHours
) {
}
