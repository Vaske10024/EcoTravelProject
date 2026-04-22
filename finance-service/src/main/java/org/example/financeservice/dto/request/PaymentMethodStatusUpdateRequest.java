package org.example.financeservice.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PaymentMethodStatusUpdateRequest {

    @Schema(example = "true")
    @NotNull(message = "Status aktivnosti je obavezan.")
    private Boolean active;
}
