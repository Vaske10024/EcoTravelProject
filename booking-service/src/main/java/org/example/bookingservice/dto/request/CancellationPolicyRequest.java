package org.example.bookingservice.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CancellationPolicyRequest {

    @Schema(example = "Besplatno otkazivanje 48h ranije")
    @NotBlank(message = "Naziv politike otkazivanja je obavezan.")
    @Size(max = 150)
    private String policyName;

    @Schema(example = "100")
    @Min(value = 0, message = "Refund mora biti izmedju 0 i 100.")
    @Max(value = 100, message = "Refund mora biti izmedju 0 i 100.")
    private Integer refundPercentage;
}
