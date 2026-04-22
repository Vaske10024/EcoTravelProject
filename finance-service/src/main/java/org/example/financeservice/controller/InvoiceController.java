package org.example.financeservice.controller;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.financeservice.dto.request.InvoiceCreateRequest;
import org.example.financeservice.dto.request.InvoiceUpdateRequest;
import org.example.financeservice.dto.request.TransactionCreateRequest;
import org.example.financeservice.dto.response.InvoiceBalanceResponse;
import org.example.financeservice.dto.response.InvoiceResponse;
import org.example.financeservice.enums.InvoiceStatus;
import org.example.financeservice.service.InvoiceService;
import org.example.financeservice.service.TransactionService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/invoices")
@RequiredArgsConstructor
@Tag(name = "Invoices", description = "Operacije nad racunima i njihovim transakcijama")
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final TransactionService transactionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Kreiranje racuna", description = "Automatski racuna totalAmount na osnovu subtotal + taxRate.")
    public InvoiceResponse create(@Valid @RequestBody InvoiceCreateRequest request) {
        return invoiceService.create(request);
    }

    @GetMapping
    @Operation(summary = "Filtriran prikaz racuna")
    public List<InvoiceResponse> getAll(@RequestParam(required = false) Long bookingId,
                                        @RequestParam(required = false) InvoiceStatus status) {
        return invoiceService.getAll(bookingId, status);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Prikaz racuna po ID-u")
    public InvoiceResponse getById(@PathVariable Long id) {
        return invoiceService.getById(id);
    }

    @GetMapping("/{id}/balance")
    @Operation(summary = "Pregled stanja duga po racunu")
    public InvoiceBalanceResponse getBalance(@PathVariable Long id) {
        return invoiceService.getBalance(id);
    }

    @PostMapping("/{id}/transactions")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Evidentiranje transakcije", description = "Menja status racuna na PARTIALLY_PAID ili PAID kada je potrebno.")
    public InvoiceResponse createTransaction(@PathVariable Long id,
                                             @Valid @RequestBody TransactionCreateRequest request) {
        return transactionService.createTransaction(id, request);
    }


    @PutMapping("/{id}")
    @Operation(summary = "Izmena racuna", description = "Dozvoljeno samo ako racun nema transakcije i nije PAID/CANCELLED.")
    public InvoiceResponse update(@PathVariable Long id, @Valid @RequestBody InvoiceUpdateRequest request) {
        return invoiceService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Brisanje racuna", description = "Dozvoljeno samo ako racun nema transakcije.")
    public void delete(@PathVariable Long id) {
        invoiceService.delete(id);
    }
}
