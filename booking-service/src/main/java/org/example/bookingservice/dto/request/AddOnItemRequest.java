package org.example.bookingservice.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class AddOnItemRequest {

    @Schema(example = "Dorucak")
    @NotBlank(message = "Naziv dodatne usluge je obavezan.")
    @Size(max = 120)
    private String serviceName;

    @Schema(example = "15.00")
    @NotNull(message = "Cena dodatne usluge je obavezna.")
    @DecimalMin(value = "0.00", inclusive = true, message = "Cena dodatne usluge ne moze biti negativna.")
    private BigDecimal price;
}
