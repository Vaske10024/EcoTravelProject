package org.example.financeservice.controller;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.financeservice.dto.request.PaymentMethodRequest;
import org.example.financeservice.dto.request.PaymentMethodStatusUpdateRequest;
import org.example.financeservice.dto.response.PaymentMethodResponse;
import org.example.financeservice.service.PaymentMethodService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payment-methods")
@RequiredArgsConstructor
@Tag(name = "Payment Methods", description = "Operacije nad metodama placanja")
public class PaymentMethodController {

    private final PaymentMethodService paymentMethodService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Kreiranje metode placanja")
    public PaymentMethodResponse create(@Valid @RequestBody PaymentMethodRequest request) {
        return paymentMethodService.create(request);
    }

    @GetMapping
    @Operation(summary = "Prikaz metoda placanja", description = "Ako se prosledi activeOnly=true ili false, radi filtriranje.")
    public List<PaymentMethodResponse> getAll(@RequestParam(required = false) Boolean activeOnly) {
        return paymentMethodService.getAll(activeOnly);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Aktivacija ili deaktivacija metode placanja")
    public PaymentMethodResponse updateStatus(@PathVariable Long id,
                                              @Valid @RequestBody PaymentMethodStatusUpdateRequest request) {
        return paymentMethodService.updateStatus(id, request);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Prikaz metode placanja po ID-u")
    public PaymentMethodResponse getById(@PathVariable Long id) {
        return paymentMethodService.getById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Izmena naziva metode placanja")
    public PaymentMethodResponse update(@PathVariable Long id, @Valid @RequestBody PaymentMethodRequest request) {
        return paymentMethodService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Brisanje metode placanja")
    public void delete(@PathVariable Long id) {
        paymentMethodService.delete(id);
    }


}
