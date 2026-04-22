package com.ecotravel.maintenance.controller;

import com.ecotravel.maintenance.dto.request.WorkOrderCreateRequest;
import com.ecotravel.maintenance.dto.request.WorkOrderStatusUpdateRequest;
import com.ecotravel.maintenance.dto.response.MaintenanceLogResponse;
import com.ecotravel.maintenance.dto.response.WorkOrderOverviewResponse;
import com.ecotravel.maintenance.dto.response.WorkOrderResponse;
import com.ecotravel.maintenance.service.WorkOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "Work Orders", description = "Upravljanje radnim nalozima i maintenance istorijom")
public class WorkOrderController {

    private final WorkOrderService workOrderService;

    public WorkOrderController(WorkOrderService workOrderService) {
        this.workOrderService = workOrderService;
    }

    @PostMapping("/api/work-orders")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Kreiraj radni nalog uz udaljenu proveru unit podataka")
    public WorkOrderResponse create(@Valid @RequestBody WorkOrderCreateRequest request) {
        return workOrderService.create(request);
    }

    @GetMapping("/api/work-orders/{id}")
    @Operation(summary = "Prikaži radni nalog po ID-u")
    public WorkOrderResponse findById(@PathVariable Long id) {
        return workOrderService.findById(id);
    }

    @GetMapping("/api/work-orders/{id}/overview")
    @Operation(summary = "Pregled naloga sa udaljenim accommodation podacima i fallback podrškom")
    public WorkOrderOverviewResponse getOverview(@PathVariable Long id) {
        return workOrderService.getOverview(id);
    }

    @GetMapping("/api/work-orders")
    @Operation(summary = "Filtriraj radne naloge po statusu, radniku i jedinici")
    public List<WorkOrderResponse> filter(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long workerId,
            @RequestParam(required = false) Long unitId
    ) {
        return workOrderService.filter(status, workerId, unitId);
    }

    @PutMapping("/api/work-orders/{id}/status")
    @Operation(summary = "Promeni status radnog naloga")
    public WorkOrderResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody WorkOrderStatusUpdateRequest request
    ) {
        return workOrderService.updateStatus(id, request);
    }

    @PutMapping("/api/work-orders/{id}/assign-worker/{workerId}")
    @Operation(summary = "Promeni dodeljenog radnika na nalogu")
    public WorkOrderResponse assignWorker(@PathVariable Long id, @PathVariable Long workerId) {
        return workOrderService.assignWorker(id, workerId);
    }

    @GetMapping("/api/units/{unitId}/maintenance-history")
    @Operation(summary = "Prikaži istoriju održavanja za jedinicu")
    public List<MaintenanceLogResponse> getHistory(@PathVariable Long unitId) {
        return workOrderService.getHistoryForUnit(unitId);
    }
}
