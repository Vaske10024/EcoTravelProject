package com.ecotravel.maintenance.pattern.strategy;

import com.ecotravel.maintenance.entity.MaintenanceTask;
import com.ecotravel.maintenance.entity.Worker;

public interface AssignmentValidationStrategy {
    boolean supports(MaintenanceTask task);
    boolean canHandle(Worker worker, MaintenanceTask task);
    String buildViolationMessage(Worker worker, MaintenanceTask task);
}
