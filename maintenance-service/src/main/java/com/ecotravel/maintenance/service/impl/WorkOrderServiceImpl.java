package com.ecotravel.maintenance.service.impl;

import com.ecotravel.maintenance.dto.request.WorkOrderCreateRequest;
import com.ecotravel.maintenance.dto.request.WorkOrderStatusUpdateRequest;
import com.ecotravel.maintenance.dto.response.*;
import com.ecotravel.maintenance.dto.response.remote.RemoteAvailabilityResponse;
import com.ecotravel.maintenance.dto.response.remote.RemotePricePreviewResponse;
import com.ecotravel.maintenance.dto.response.remote.RemoteUnitSummaryResponse;
import com.ecotravel.maintenance.entity.*;
import com.ecotravel.maintenance.exception.BusinessRuleException;
import com.ecotravel.maintenance.exception.ResourceNotFoundException;
import com.ecotravel.maintenance.mapper.MaintenanceMapper;
import com.ecotravel.maintenance.repository.MaintenanceLogRepository;
import com.ecotravel.maintenance.repository.MaintenanceTaskRepository;
import com.ecotravel.maintenance.repository.WorkOrderRepository;
import com.ecotravel.maintenance.repository.WorkerRepository;
import com.ecotravel.maintenance.service.AccommodationGatewayService;
import com.ecotravel.maintenance.service.WorkOrderService;
import com.ecotravel.maintenance.service.WorkOrderValidationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class WorkOrderServiceImpl implements WorkOrderService {

    private final WorkOrderRepository workOrderRepository;
    private final WorkerRepository workerRepository;
    private final MaintenanceTaskRepository taskRepository;
    private final MaintenanceLogRepository logRepository;
    private final AccommodationGatewayService accommodationGatewayService;
    private final WorkOrderValidationService validationService;

    public WorkOrderServiceImpl(
            WorkOrderRepository workOrderRepository,
            WorkerRepository workerRepository,
            MaintenanceTaskRepository taskRepository,
            MaintenanceLogRepository logRepository,
            AccommodationGatewayService accommodationGatewayService,
            WorkOrderValidationService validationService
    ) {
        this.workOrderRepository = workOrderRepository;
        this.workerRepository = workerRepository;
        this.taskRepository = taskRepository;
        this.logRepository = logRepository;
        this.accommodationGatewayService = accommodationGatewayService;
        this.validationService = validationService;
    }

    @Override
    public WorkOrderResponse create(WorkOrderCreateRequest request) {
        Worker worker = workerRepository.findById(request.workerId())
                .orElseThrow(() -> new ResourceNotFoundException("Worker nije pronađen: " + request.workerId()));

        MaintenanceTask task = taskRepository.findById(request.taskId())
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance task nije pronađen: " + request.taskId()));

        LocalDate maintenanceDay = request.scheduledFor().toLocalDate();

        RemoteUnitSummaryResponse remoteUnit = accommodationGatewayService.fetchUnitSummary(request.unitId());
        RemoteAvailabilityResponse availability = accommodationGatewayService.fetchAvailability(
                request.unitId(),
                maintenanceDay,
                maintenanceDay.plusDays(1)
        );

        validationService.validateRemoteUnitReadinessForWrite(request.unitId(), remoteUnit, availability);
        validationService.validateWorkerCompatibility(worker, task);
        validationService.validateWorkerCapacity(worker, request.scheduledFor(), null);
        validationService.validateNoDuplicateOpenOrder(request.unitId(), task.getId(), request.scheduledFor());

        WorkOrder workOrder = new WorkOrder(
                request.unitId(),
                worker,
                task,
                WorkOrderStatus.PENDING,
                request.scheduledFor(),
                request.notes()
        );

        return MaintenanceMapper.toWorkOrderResponse(workOrderRepository.save(workOrder));
    }

    @Override
    @Transactional(readOnly = true)
    public WorkOrderResponse findById(Long id) {
        return MaintenanceMapper.toWorkOrderResponse(getWorkOrderOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkOrderResponse> filter(String status, Long workerId, Long unitId) {
        WorkOrderStatus parsedStatus = null;
        if (status != null && !status.isBlank()) {
            try {
                parsedStatus = WorkOrderStatus.valueOf(status.trim().toUpperCase());
            } catch (IllegalArgumentException ex) {
                throw new BusinessRuleException("Nepoznat status: " + status);
            }
        }

        WorkOrderStatus finalParsedStatus = parsedStatus;
        return workOrderRepository.findAll().stream()
                .filter(order -> finalParsedStatus == null || order.getStatus() == finalParsedStatus)
                .filter(order -> workerId == null || order.getWorker().getId().equals(workerId))
                .filter(order -> unitId == null || order.getUnitId().equals(unitId))
                .map(MaintenanceMapper::toWorkOrderResponse)
                .toList();
    }

    @Override
    public WorkOrderResponse updateStatus(Long id, WorkOrderStatusUpdateRequest request) {
        WorkOrder workOrder = getWorkOrderOrThrow(id);
        validateTransition(workOrder.getStatus(), request.status());

        workOrder.setStatus(request.status());

        if (request.status() == WorkOrderStatus.COMPLETED) {
            LocalDateTime completionTime = LocalDateTime.now();
            workOrder.setCompletionDate(completionTime);

            MaintenanceLog log = new MaintenanceLog(
                    workOrder.getId(),
                    workOrder.getUnitId(),
                    workOrder.getTask().getTaskName(),
                    workOrder.getWorker().getFirstName() + " " + workOrder.getWorker().getLastName(),
                    completionTime,
                    workOrder.getNotes()
            );
            logRepository.save(log);
        }

        return MaintenanceMapper.toWorkOrderResponse(workOrderRepository.save(workOrder));
    }

    @Override
    public WorkOrderResponse assignWorker(Long workOrderId, Long workerId) {
        WorkOrder workOrder = getWorkOrderOrThrow(workOrderId);

        if (workOrder.getStatus() == WorkOrderStatus.COMPLETED) {
            throw new BusinessRuleException("Completed nalogu nije moguće menjati radnika.");
        }

        if (workOrder.getWorker().getId().equals(workerId)) {
            return MaintenanceMapper.toWorkOrderResponse(workOrder);
        }

        Worker worker = workerRepository.findById(workerId)
                .orElseThrow(() -> new ResourceNotFoundException("Worker nije pronađen: " + workerId));

        validationService.validateWorkerCompatibility(worker, workOrder.getTask());
        validationService.validateWorkerCapacity(worker, workOrder.getScheduledFor(), workOrderId);

        workOrder.setWorker(worker);
        return MaintenanceMapper.toWorkOrderResponse(workOrderRepository.save(workOrder));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MaintenanceLogResponse> getHistoryForUnit(Long unitId) {
        return logRepository.findByUnitIdOrderByCompletedAtDesc(unitId).stream()
                .map(MaintenanceMapper::toLogResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public WorkOrderOverviewResponse getOverview(Long id) {
        WorkOrder workOrder = getWorkOrderOrThrow(id);
        LocalDate startDate = workOrder.getScheduledFor().toLocalDate();
        RemoteUnitSummaryResponse remoteUnit = accommodationGatewayService.fetchUnitSummary(workOrder.getUnitId());
        RemotePricePreviewResponse pricePreview = accommodationGatewayService.fetchPricePreview(
                workOrder.getUnitId(),
                startDate,
                startDate.plusDays(1)
        );

        boolean degraded = remoteUnit.fallback() || pricePreview.fallback();
        String message = degraded
                ? "Pregled je vraćen u degraded modu zato što accommodation-service nije bio potpuno dostupan."
                : "Pregled sadrži potpune podatke iz oba mikroservisa.";

        return new WorkOrderOverviewResponse(
                MaintenanceMapper.toWorkOrderResponse(workOrder),
                remoteUnit,
                pricePreview,
                degraded,
                message
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkerLoadSummaryResponse> getWorkerLoadSummary() {
        return workOrderRepository.findWorkerLoadSummary();
    }

    @Override
    @Transactional(readOnly = true)
    public List<UnitMaintenanceSummaryResponse> getUnitMaintenanceSummary() {
        return workOrderRepository.findUnitMaintenanceSummary();
    }

    private WorkOrder getWorkOrderOrThrow(Long id) {
        return workOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Work order nije pronađen: " + id));
    }

    private void validateTransition(WorkOrderStatus currentStatus, WorkOrderStatus newStatus) {
        if (currentStatus == WorkOrderStatus.COMPLETED) {
            throw new BusinessRuleException("Completed nalog ne može menjati status.");
        }

        if (currentStatus == newStatus) {
            throw new BusinessRuleException("Novi status mora biti različit od trenutnog statusa.");
        }

        if (currentStatus == WorkOrderStatus.PENDING && newStatus == WorkOrderStatus.COMPLETED) {
            return;
        }
        if (currentStatus == WorkOrderStatus.PENDING && newStatus == WorkOrderStatus.IN_PROGRESS) {
            return;
        }
        if (currentStatus == WorkOrderStatus.IN_PROGRESS && newStatus == WorkOrderStatus.COMPLETED) {
            return;
        }

        throw new BusinessRuleException("Nedozvoljen prelaz statusa: " + currentStatus + " -> " + newStatus);
    }

    private String enrichNotes(String originalNotes,
                               RemoteUnitSummaryResponse remoteUnit,
                               RemoteAvailabilityResponse availability) {
        if (!remoteUnit.fallback() && !availability.fallback()) {
            return originalNotes;
        }

        return originalNotes + " | REMOTE-VALIDATION-DEGRADED: "
                + remoteUnit.message() + " / " + availability.message();
    }
}
