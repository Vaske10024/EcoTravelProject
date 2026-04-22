package org.example.financeservice.dto.response;

import lombok.Builder;
import lombok.Getter;
import org.example.financeservice.enums.InvoiceStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@Builder
public class InvoiceResponse {
    private Long id;
    private Long bookingId;
    private RemoteBookingSummaryResponse bookingSummary;
    private TaxRateResponse taxRate;
    private BigDecimal subtotal;
    private BigDecimal totalAmount;
    private LocalDate dueDate;
    private InvoiceStatus status;
    private BigDecimal paidAmount;
    private BigDecimal remainingAmount;
    private List<TransactionResponse> transactions;
}