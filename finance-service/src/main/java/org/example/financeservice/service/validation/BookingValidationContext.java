package org.example.financeservice.service.validation;

import lombok.Builder;
import lombok.Getter;
import org.example.financeservice.dto.response.RemoteBookingFinancialDetailsResponse;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Builder
public class BookingValidationContext {
    private RemoteBookingFinancialDetailsResponse booking;
    private BigDecimal invoiceSubtotal;
    private LocalDate dueDate;
    private BigDecimal paymentAmount;
}