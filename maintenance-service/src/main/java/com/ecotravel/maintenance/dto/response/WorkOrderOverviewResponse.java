package com.ecotravel.maintenance.dto.response;

import com.ecotravel.maintenance.dto.response.remote.RemotePricePreviewResponse;
import com.ecotravel.maintenance.dto.response.remote.RemoteUnitSummaryResponse;

public record WorkOrderOverviewResponse(
        WorkOrderResponse workOrder,
        RemoteUnitSummaryResponse unit,
        RemotePricePreviewResponse pricePreview,
        boolean degradedMode,
        String message
) {
}
