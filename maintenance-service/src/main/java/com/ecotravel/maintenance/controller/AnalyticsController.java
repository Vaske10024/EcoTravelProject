package com.ecotravel.maintenance.controller;

import com.ecotravel.maintenance.dto.response.UnitMaintenanceSummaryResponse;
import com.ecotravel.maintenance.dto.response.WorkerLoadSummaryResponse;
import com.ecotravel.maintenance.service.WorkOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Tag(name = "Analytics & Monitoring", description = "Složeni upiti i operativni pregledi")
public class AnalyticsController {

    private final WorkOrderService workOrderService;

    public AnalyticsController(WorkOrderService workOrderService) {
        this.workOrderService = workOrderService;
    }

    @GetMapping("/api/analytics/workers/load")
    @Operation(summary = "Složeni agregacioni pregled opterećenja radnika")
    public List<WorkerLoadSummaryResponse> workerLoadSummary() {
        return workOrderService.getWorkerLoadSummary();
    }

    @GetMapping("/api/analytics/units/maintenance-summary")
    @Operation(summary = "Složeni agregacioni pregled održavanja po smeštajnoj jedinici")
    public List<UnitMaintenanceSummaryResponse> unitMaintenanceSummary() {
        return workOrderService.getUnitMaintenanceSummary();
    }
}
