package org.example.financeservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.financeservice.dto.request.TaxRateRequest;
import org.example.financeservice.dto.response.TaxRateResponse;
import org.example.financeservice.service.TaxRateService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tax-rates")
@RequiredArgsConstructor
@Tag(name = "Tax Rates", description = "Operacije nad poreskim stopama")
public class TaxRateController {

    private final TaxRateService taxRateService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Kreiranje poreske stope")
    public TaxRateResponse create(@Valid @RequestBody TaxRateRequest request) {
        return taxRateService.create(request);
    }

    @GetMapping
    @Operation(summary = "Prikaz svih poreskih stopa")
    public List<TaxRateResponse> getAll() {
        return taxRateService.getAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Prikaz poreske stope po ID-u")
    public TaxRateResponse getById(@PathVariable Long id) {
        return taxRateService.getById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Izmena poreske stope")
    public TaxRateResponse update(@PathVariable Long id, @Valid @RequestBody TaxRateRequest request) {
        return taxRateService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Brisanje poreske stope")
    public void delete(@PathVariable Long id) {
        taxRateService.delete(id);
    }
}
