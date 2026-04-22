package com.ecotravel.maintenance.dto.response;

import java.time.LocalDateTime;

public record MaintenanceLogResponse(
        Long id,
        Long workOrderId,
        Long unitId,
        String taskPerformed,
        String workerName,
        LocalDateTime completedAt,
        String notes
) {
}
