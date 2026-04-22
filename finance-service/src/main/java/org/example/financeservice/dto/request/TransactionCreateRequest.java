package org.example.financeservice.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class TransactionCreateRequest {

    @Schema(example = "1")
    @NotNull(message = "Payment method ID je obavezan.")
    private Long paymentMethodId;

    @Schema(example = "60.00")
    @NotNull(message = "Iznos transakcije je obavezan.")
    @DecimalMin(value = "0.01", inclusive = true, message = "Iznos transakcije mora biti veci od 0.")
    private BigDecimal amount;

    @Schema(example = "PAYPAL-TX-12345")
    @Size(max = 150, message = "Eksterni ID transakcije ne sme biti duzi od 150 karaktera.")
    private String externalTransactionId;
}