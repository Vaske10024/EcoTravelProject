package com.ecotravel.maintenance.controller;

import com.ecotravel.maintenance.dto.request.WorkerCreateRequest;
import com.ecotravel.maintenance.dto.response.WorkerResponse;
import com.ecotravel.maintenance.service.WorkerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workers")
@Tag(name = "Workers", description = "Upravljanje radnicima")
public class WorkerController {

    private final WorkerService workerService;

    public WorkerController(WorkerService workerService) {
        this.workerService = workerService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Kreiraj radnika")
    public WorkerResponse create(@Valid @RequestBody WorkerCreateRequest request) {
        return workerService.create(request);
    }

    @GetMapping
    @Operation(summary = "Prikaži sve radnike")
    public List<WorkerResponse> findAll() {
        return workerService.findAll();
    }
}
