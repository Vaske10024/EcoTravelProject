package com.ecotravel.maintenance.pattern.factory;

import com.ecotravel.maintenance.entity.MaintenanceTask;
import com.ecotravel.maintenance.pattern.strategy.AssignmentValidationStrategy;
import com.ecotravel.maintenance.pattern.strategy.GenericTaskStrategy;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AssignmentStrategyFactory {

    private final List<AssignmentValidationStrategy> strategies;
    private final GenericTaskStrategy genericTaskStrategy;

    public AssignmentStrategyFactory(List<AssignmentValidationStrategy> strategies, GenericTaskStrategy genericTaskStrategy) {
        this.strategies = strategies;
        this.genericTaskStrategy = genericTaskStrategy;
    }

    public AssignmentValidationStrategy forTask(MaintenanceTask task) {
        return strategies.stream()
                .filter(strategy -> !(strategy instanceof GenericTaskStrategy))
                .filter(strategy -> strategy.supports(task))
                .findFirst()
                .orElse(genericTaskStrategy);
    }
}
