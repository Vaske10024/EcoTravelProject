package com.ecotravel.maintenance.dto.response;

import com.ecotravel.maintenance.entity.WorkOrderStatus;

import java.time.LocalDateTime;

public record WorkOrderResponse(
        Long id,
        Long unitId,
        WorkerResponse worker,
        MaintenanceTaskResponse task,
        WorkOrderStatus status,
        LocalDateTime scheduledFor,
        LocalDateTime completionDate,
        String notes
) {
}
