package org.example.bookingservice.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class AddOnItemResponse {

    private Long id;
    private String serviceName;
    private BigDecimal price;
}
