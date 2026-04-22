package com.ecotravel.accommodation.controller;

import com.ecotravel.accommodation.dto.request.FacilityCreateRequest;
import com.ecotravel.accommodation.dto.response.FacilityResponse;
import com.ecotravel.accommodation.service.FacilityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/facilities")
@Tag(name = "Facilities", description = "Upravljanje sadržajima smeštaja")
public class FacilityController {

    private final FacilityService facilityService;

    public FacilityController(FacilityService facilityService) {
        this.facilityService = facilityService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Kreiraj novi sadržaj")
    public FacilityResponse create(@Valid @RequestBody FacilityCreateRequest request) {
        return facilityService.create(request);
    }

    @GetMapping
    @Operation(summary = "Prikaži sve sadržaje")
    public List<FacilityResponse> findAll() {
        return facilityService.findAll();
    }
}
