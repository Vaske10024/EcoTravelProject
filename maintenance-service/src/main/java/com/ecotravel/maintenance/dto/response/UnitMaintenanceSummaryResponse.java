package com.ecotravel.maintenance.dto.response;

import java.time.LocalDateTime;

public record UnitMaintenanceSummaryResponse(
        Long unitId,
        Long totalOrders,
        Long completedOrders,
        Long openOrders,
        Long totalEstimatedHours,
        LocalDateTime lastScheduledAt
) {
}
