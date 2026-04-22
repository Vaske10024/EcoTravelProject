package org.example.financeservice.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class TaxRateResponse {

    private Long id;
    private String taxName;
    private BigDecimal percentage;
}
