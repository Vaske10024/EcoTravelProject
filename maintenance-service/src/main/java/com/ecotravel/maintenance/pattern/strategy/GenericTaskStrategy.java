package com.ecotravel.maintenance.pattern.strategy;

import com.ecotravel.maintenance.entity.MaintenanceTask;
import com.ecotravel.maintenance.entity.Worker;
import org.springframework.stereotype.Component;

@Component
public class GenericTaskStrategy implements AssignmentValidationStrategy {

    @Override
    public boolean supports(MaintenanceTask task) {
        return true;
    }

    @Override
    public boolean canHandle(Worker worker, MaintenanceTask task) {
        return worker.getSpeciality() != null && !worker.getSpeciality().isBlank();
    }

    @Override
    public String buildViolationMessage(Worker worker, MaintenanceTask task) {
        return "Worker nema odgovarajuću specijalnost za task '" + task.getTaskName() + "'.";
    }
}
