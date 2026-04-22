package org.example.financeservice.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Builder
public class RemoteBookingFinancialDetailsResponse {
    private Long bookingId;
    private Long guestId;
    private Long unitId;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal totalPrice;
    private String status;
    private boolean serviceAvailable;
    private String message;
}