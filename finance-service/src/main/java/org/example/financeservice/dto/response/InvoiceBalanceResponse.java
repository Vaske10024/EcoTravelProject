package org.example.financeservice.dto.response;

import lombok.Builder;
import lombok.Getter;
import org.example.financeservice.enums.InvoiceStatus;

import java.math.BigDecimal;

@Getter
@Builder
public class InvoiceBalanceResponse {
    private Long invoiceId;
    private RemoteBookingSummaryResponse bookingSummary;
    private InvoiceStatus status;
    private BigDecimal totalAmount;
    private BigDecimal paidAmount;
    private BigDecimal remainingAmount;
}