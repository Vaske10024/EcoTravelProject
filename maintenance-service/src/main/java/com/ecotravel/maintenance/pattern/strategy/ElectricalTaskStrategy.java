package com.ecotravel.maintenance.pattern.strategy;

import com.ecotravel.maintenance.entity.MaintenanceTask;
import com.ecotravel.maintenance.entity.Worker;
import org.springframework.stereotype.Component;

@Component
public class ElectricalTaskStrategy implements AssignmentValidationStrategy {

    @Override
    public boolean supports(MaintenanceTask task) {
        String name = task.getTaskName() == null ? "" : task.getTaskName().toLowerCase();
        return name.contains("struj") || name.contains("klim") || name.contains("elektr");
    }

    @Override
    public boolean canHandle(Worker worker, MaintenanceTask task) {
        return worker.getSpeciality() != null && worker.getSpeciality().toLowerCase().contains("elektr");
    }

    @Override
    public String buildViolationMessage(Worker worker, MaintenanceTask task) {
        return "Task '" + task.getTaskName() + "' zahteva električara, a worker '"
                + worker.getFirstName() + " " + worker.getLastName() + "' ima specijalnost '"
                + worker.getSpeciality() + "'.";
    }
}
