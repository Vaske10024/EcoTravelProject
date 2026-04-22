package com.ecotravel.maintenance.mapper;

import com.ecotravel.maintenance.dto.response.MaintenanceLogResponse;
import com.ecotravel.maintenance.dto.response.MaintenanceTaskResponse;
import com.ecotravel.maintenance.dto.response.WorkOrderResponse;
import com.ecotravel.maintenance.dto.response.WorkerResponse;
import com.ecotravel.maintenance.entity.MaintenanceLog;
import com.ecotravel.maintenance.entity.MaintenanceTask;
import com.ecotravel.maintenance.entity.WorkOrder;
import com.ecotravel.maintenance.entity.Worker;

public final class MaintenanceMapper {

    private MaintenanceMapper() {
    }

    public static WorkerResponse toWorkerResponse(Worker worker) {
        return new WorkerResponse(worker.getId(), worker.getFirstName(), worker.getLastName(), worker.getSpeciality());
    }

    public static MaintenanceTaskResponse toTaskResponse(MaintenanceTask task) {
        return new MaintenanceTaskResponse(task.getId(), task.getTaskName(), task.getEstimatedDurationHours());
    }

    public static WorkOrderResponse toWorkOrderResponse(WorkOrder workOrder) {
        return new WorkOrderResponse(
                workOrder.getId(),
                workOrder.getUnitId(),
                toWorkerResponse(workOrder.getWorker()),
                toTaskResponse(workOrder.getTask()),
                workOrder.getStatus(),
                workOrder.getScheduledFor(),
                workOrder.getCompletionDate(),
                workOrder.getNotes()
        );
    }

    public static MaintenanceLogResponse toLogResponse(MaintenanceLog log) {
        return new MaintenanceLogResponse(
                log.getId(),
                log.getWorkOrderId(),
                log.getUnitId(),
                log.getTaskPerformed(),
                log.getWorkerName(),
                log.getCompletedAt(),
                log.getNotes()
        );
    }
}
