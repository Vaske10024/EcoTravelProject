package org.example.financeservice.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PaymentMethodResponse {

    private Long id;
    private String methodName;
    private boolean active;
}
