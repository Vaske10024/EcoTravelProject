package com.ecotravel.maintenance.service;

import com.ecotravel.maintenance.dto.request.WorkOrderCreateRequest;
import com.ecotravel.maintenance.dto.request.WorkOrderStatusUpdateRequest;
import com.ecotravel.maintenance.dto.response.*;

import java.util.List;

public interface WorkOrderService {
    WorkOrderResponse create(WorkOrderCreateRequest request);
    WorkOrderResponse findById(Long id);
    List<WorkOrderResponse> filter(String status, Long workerId, Long unitId);
    WorkOrderResponse updateStatus(Long id, WorkOrderStatusUpdateRequest request);
    WorkOrderResponse assignWorker(Long workOrderId, Long workerId);
    List<MaintenanceLogResponse> getHistoryForUnit(Long unitId);
    WorkOrderOverviewResponse getOverview(Long id);
    List<WorkerLoadSummaryResponse> getWorkerLoadSummary();
    List<UnitMaintenanceSummaryResponse> getUnitMaintenanceSummary();
}
