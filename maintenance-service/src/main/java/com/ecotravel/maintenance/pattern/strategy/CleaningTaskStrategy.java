package com.ecotravel.maintenance.pattern.strategy;

import com.ecotravel.maintenance.entity.MaintenanceTask;
import com.ecotravel.maintenance.entity.Worker;
import org.springframework.stereotype.Component;

@Component
public class CleaningTaskStrategy implements AssignmentValidationStrategy {

    @Override
    public boolean supports(MaintenanceTask task) {
        return task.getTaskName() != null && (task.getTaskName().toLowerCase().contains("čiš")
                || task.getTaskName().toLowerCase().contains("cisc"));
    }

    @Override
    public boolean canHandle(Worker worker, MaintenanceTask task) {
        return worker.getSpeciality() != null && worker.getSpeciality().toLowerCase().contains("higij");
    }

    @Override
    public String buildViolationMessage(Worker worker, MaintenanceTask task) {
        return "Task '" + task.getTaskName() + "' zahteva higijeničara, a worker '"
                + worker.getFirstName() + " " + worker.getLastName() + "' ima specijalnost '"
                + worker.getSpeciality() + "'.";
    }
}
