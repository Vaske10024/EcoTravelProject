package org.example.financeservice.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class TaxRateRequest {

    @Schema(example = "PDV")
    @NotBlank(message = "Naziv poreza je obavezan.")
    @Size(max = 100)
    private String taxName;

    @Schema(example = "20.00")
    @NotNull(message = "Poreski procenat je obavezan.")
    @DecimalMin(value = "0.00", inclusive = true, message = "Poreska stopa ne moze biti negativna.")
    @DecimalMax(value = "100.00", inclusive = true, message = "Poreska stopa ne moze biti veca od 100.")
    private BigDecimal percentage;
}
