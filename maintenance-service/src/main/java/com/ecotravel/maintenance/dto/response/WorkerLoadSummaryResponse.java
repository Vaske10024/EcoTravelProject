package com.ecotravel.maintenance.dto.response;

public record WorkerLoadSummaryResponse(
        Long workerId,
        String workerName,
        String speciality,
        Long totalOrders,
        Long pendingOrders,
        Long inProgressOrders,
        Double averageEstimatedHours
) {
}
