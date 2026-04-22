package com.ecotravel.maintenance.service;

import com.ecotravel.maintenance.dto.response.remote.RemoteAvailabilityResponse;
import com.ecotravel.maintenance.dto.response.remote.RemoteUnitSummaryResponse;
import com.ecotravel.maintenance.entity.MaintenanceTask;
import com.ecotravel.maintenance.entity.WorkOrderStatus;
import com.ecotravel.maintenance.entity.Worker;
import com.ecotravel.maintenance.exception.BusinessRuleException;
import com.ecotravel.maintenance.exception.ResourceNotFoundException;
import com.ecotravel.maintenance.pattern.factory.AssignmentStrategyFactory;
import com.ecotravel.maintenance.pattern.strategy.AssignmentValidationStrategy;
import com.ecotravel.maintenance.repository.WorkOrderRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class WorkOrderValidationService {

    private final AssignmentStrategyFactory assignmentStrategyFactory;
    private final WorkOrderRepository workOrderRepository;

    public WorkOrderValidationService(AssignmentStrategyFactory assignmentStrategyFactory,
                                      WorkOrderRepository workOrderRepository) {
        this.assignmentStrategyFactory = assignmentStrategyFactory;
        this.workOrderRepository = workOrderRepository;
    }

    public void validateRemoteUnitReadiness(Long unitId,
                                            RemoteUnitSummaryResponse summary,
                                            RemoteAvailabilityResponse availability) {
        if (summary.fallback() || availability.fallback()) {
            return;
        }

        if (!summary.exists()) {
            throw new ResourceNotFoundException("Remote unit nije pronađen: " + unitId);
        }

        if (!availability.available()) {
            throw new BusinessRuleException("Jedinica " + unitId + " nije dostupna za planirani termin održavanja.");
        }
    }
    public void validateRemoteUnitReadinessForWrite(Long unitId,
                                                    RemoteUnitSummaryResponse summary,
                                                    RemoteAvailabilityResponse availability) {
        if (summary.fallback() || availability.fallback()) {
            throw new BusinessRuleException(
                    "Nije moguće kreirati ili menjati radni nalog dok accommodation-service nije dostupan."
            );
        }

        if (!summary.exists()) {
            throw new ResourceNotFoundException("Remote unit nije pronađen: " + unitId);
        }

        if (!availability.available()) {
            throw new BusinessRuleException(
                    "Jedinica " + unitId + " nije dostupna za planirani termin održavanja."
            );
        }
    }
    public void validateWorkerCompatibility(Worker worker, MaintenanceTask task) {
        AssignmentValidationStrategy strategy = assignmentStrategyFactory.forTask(task);
        if (!strategy.canHandle(worker, task)) {
            throw new BusinessRuleException(strategy.buildViolationMessage(worker, task));
        }
    }

    public void validateWorkerCapacity(Worker worker,
                                       LocalDateTime scheduledFor,
                                       Long excludeWorkOrderId) {
        LocalDateTime windowStart = scheduledFor.toLocalDate().atStartOfDay();
        LocalDateTime windowEnd = windowStart.plusDays(1);

        long activeAssignments = workOrderRepository.countActiveAssignmentsForWorker(
                worker.getId(),
                windowStart,
                windowEnd,
                List.of(WorkOrderStatus.PENDING, WorkOrderStatus.IN_PROGRESS),
                excludeWorkOrderId
        );

        if (activeAssignments >= 3) {
            throw new BusinessRuleException(
                    "Worker " + worker.getFirstName() + " " + worker.getLastName()
                            + " već ima maksimalan broj aktivnih naloga za taj dan."
            );
        }
    }

    public void validateNoDuplicateOpenOrder(Long unitId, Long taskId, LocalDateTime scheduledFor) {
        LocalDateTime windowStart = scheduledFor.toLocalDate().atStartOfDay();
        LocalDateTime windowEnd = windowStart.plusDays(1);
        long duplicates = workOrderRepository.countOpenOrdersForUnitAndTask(
                unitId,
                taskId,
                windowStart,
                windowEnd,
                List.of(WorkOrderStatus.PENDING, WorkOrderStatus.IN_PROGRESS)
        );

        if (duplicates > 0) {
            throw new BusinessRuleException("Za isti unit i task već postoji otvoren nalog u tom danu.");
        }
    }
}
