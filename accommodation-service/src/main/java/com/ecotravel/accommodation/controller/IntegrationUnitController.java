package com.ecotravel.accommodation.controller;

import com.ecotravel.accommodation.dto.response.integration.RemoteAvailabilityResponse;
import com.ecotravel.accommodation.dto.response.integration.RemotePricePreviewResponse;
import com.ecotravel.accommodation.dto.response.integration.RemoteUnitSummaryResponse;
import com.ecotravel.accommodation.dto.response.integration.SimulationStatusResponse;
import com.ecotravel.accommodation.service.FailureSimulationService;
import com.ecotravel.accommodation.service.IntegrationUnitService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/internal")
@Tag(name = "Internal Integration API", description = "DTO-only endpointi namenjeni komunikaciji između mikroservisa")
public class IntegrationUnitController {

    private final IntegrationUnitService integrationUnitService;
    private final FailureSimulationService failureSimulationService;

    public IntegrationUnitController(IntegrationUnitService integrationUnitService,
                                     FailureSimulationService failureSimulationService) {
        this.integrationUnitService = integrationUnitService;
        this.failureSimulationService = failureSimulationService;
    }

    @GetMapping("/units/{id}/summary")
    @Operation(summary = "Interni DTO prikaz osnovnih podataka o unit-u")
    public RemoteUnitSummaryResponse getUnitSummary(@PathVariable Long id) {
        return integrationUnitService.getUnitSummary(id);
    }

    @GetMapping("/units/{id}/availability")
    @Operation(summary = "Interna provera dostupnosti unit-a")
    public RemoteAvailabilityResponse checkAvailability(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        return integrationUnitService.checkAvailability(id, startDate, endDate);
    }

    @GetMapping("/units/{id}/price-preview")
    @Operation(summary = "Interni obračun cene za zadati period")
    public RemotePricePreviewResponse getPricePreview(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        return integrationUnitService.getPricePreview(id, startDate, endDate);
    }

    @PostMapping("/simulation/failure/{enabled}")
    @Operation(summary = "Uključi ili isključi simulaciju kvara accommodation-service mikroservisa")
    public SimulationStatusResponse toggleFailureMode(@PathVariable boolean enabled) {
        boolean state = failureSimulationService.setFailureMode(enabled);
        return new SimulationStatusResponse(state,
                state ? "Simulacija kvara je uključena." : "Simulacija kvara je isključena.");
    }
}
