package com.ecotravel.maintenance.controller;

import com.ecotravel.maintenance.dto.request.MaintenanceTaskCreateRequest;
import com.ecotravel.maintenance.dto.response.MaintenanceTaskResponse;
import com.ecotravel.maintenance.service.MaintenanceTaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@Tag(name = "Maintenance Tasks", description = "Upravljanje vrstama maintenance zadataka")
public class MaintenanceTaskController {

    private final MaintenanceTaskService taskService;

    public MaintenanceTaskController(MaintenanceTaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Kreiraj maintenance zadatak")
    public MaintenanceTaskResponse create(@Valid @RequestBody MaintenanceTaskCreateRequest request) {
        return taskService.create(request);
    }

    @GetMapping
    @Operation(summary = "Prikaži sve maintenance zadatke")
    public List<MaintenanceTaskResponse> findAll() {
        return taskService.findAll();
    }
}
