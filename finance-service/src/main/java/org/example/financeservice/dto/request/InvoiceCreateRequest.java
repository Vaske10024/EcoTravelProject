package org.example.financeservice.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class InvoiceCreateRequest {

    @Schema(example = "1")
    @NotNull(message = "Booking ID je obavezan.")
    private Long bookingId;

    @Schema(example = "1")
    @NotNull(message = "Tax rate ID je obavezan.")
    private Long taxRateId;

    @Schema(example = "120.00")
    @NotNull(message = "Subtotal je obavezan.")
    @DecimalMin(value = "0.00", inclusive = false, message = "Subtotal mora biti veci od 0.")
    private BigDecimal subtotal;

    @Schema(example = "2026-07-20")
    @NotNull(message = "Datum dospeca je obavezan.")
    @FutureOrPresent(message = "Datum dospeca ne moze biti u proslosti.")
    private LocalDate dueDate;
}
