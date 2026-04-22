package com.ecotravel.accommodation.controller;

import com.ecotravel.accommodation.dto.request.AvailabilityBlockRequest;
import com.ecotravel.accommodation.dto.request.UnitCreateRequest;
import com.ecotravel.accommodation.dto.request.UnitUpdateRequest;
import com.ecotravel.accommodation.dto.response.AvailabilityBlockResponse;
import com.ecotravel.accommodation.dto.response.PriceEstimateResponse;
import com.ecotravel.accommodation.dto.response.UnitResponse;
import com.ecotravel.accommodation.service.UnitService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/units")
@Tag(name = "Units", description = "Upravljanje smeštajnim jedinicama")
public class UnitController {

    private final UnitService unitService;

    public UnitController(UnitService unitService) {
        this.unitService = unitService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Kreiraj smeštajnu jedinicu")
    public UnitResponse create(@Valid @RequestBody UnitCreateRequest request) {
        return unitService.create(request);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Prikaži smeštajnu jedinicu po ID-u")
    public UnitResponse findById(@PathVariable Long id) {
        return unitService.findById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Izmeni smeštajnu jedinicu")
    public UnitResponse update(@PathVariable Long id, @Valid @RequestBody UnitUpdateRequest request) {
        return unitService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Obriši smeštajnu jedinicu")
    public void delete(@PathVariable Long id) {
        unitService.delete(id);
    }

    @GetMapping("/search")
    @Operation(summary = "Pretraga smeštajnih jedinica po filtrima")
    public List<UnitResponse> search(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate availableFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate availableTo
    ) {
        return unitService.search(city, type, maxPrice, availableFrom, availableTo);
    }

    @PostMapping("/{id}/facilities/{facilityId}")
    @Operation(summary = "Dodaj sadržaj smeštajnoj jedinici")
    public UnitResponse addFacility(@PathVariable Long id, @PathVariable Long facilityId) {
        return unitService.addFacility(id, facilityId);
    }

    @PostMapping("/{id}/availability-blocks")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Dodaj blokirani termin za jedinicu")
    public AvailabilityBlockResponse addAvailabilityBlock(
            @PathVariable Long id,
            @Valid @RequestBody AvailabilityBlockRequest request
    ) {
        return unitService.addAvailabilityBlock(id, request);
    }

    @GetMapping("/{id}/price-estimate")
    @Operation(summary = "Izračunaj procenjenu cenu boravka")
    public PriceEstimateResponse estimatePrice(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        return unitService.estimatePrice(id, startDate, endDate);
    }
}
