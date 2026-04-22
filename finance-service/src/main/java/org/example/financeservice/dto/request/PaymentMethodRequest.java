package org.example.financeservice.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PaymentMethodRequest {

    @Schema(example = "Kartica")
    @NotBlank(message = "Naziv metode placanja je obavezan.")
    @Size(max = 80)
    private String methodName;
}
