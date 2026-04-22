package org.example.financeservice.service;

import lombok.RequiredArgsConstructor;
import org.example.financeservice.entity.Invoice;
import org.example.financeservice.enums.InvoiceStatus;
import org.example.financeservice.repository.InvoiceRepository;
import org.example.financeservice.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class InvoiceStatusResolver {

    private final TransactionRepository transactionRepository;
    private final InvoiceRepository invoiceRepository;

    @Transactional
    public InvoiceStatus resolveAndPersist(Invoice invoice) {
        BigDecimal paidAmount = transactionRepository.sumAmountByInvoiceId(invoice.getId());
        if (paidAmount == null) {
            paidAmount = BigDecimal.ZERO;
        }
        paidAmount = paidAmount.setScale(2, RoundingMode.HALF_UP);

        BigDecimal remainingAmount = invoice.getTotalAmount().subtract(paidAmount);
        InvoiceStatus resolvedStatus;

        if (remainingAmount.compareTo(BigDecimal.ZERO) <= 0) {
            resolvedStatus = InvoiceStatus.PAID;
        } else if (isOverdue(invoice)) {
            resolvedStatus = InvoiceStatus.OVERDUE;
        } else if (paidAmount.compareTo(BigDecimal.ZERO) > 0) {
            resolvedStatus = InvoiceStatus.PARTIALLY_PAID;
        } else {
            resolvedStatus = InvoiceStatus.PENDING;
        }

        if (invoice.getStatus() != resolvedStatus) {
            invoice.setStatus(resolvedStatus);
            invoiceRepository.save(invoice);
        }

        return resolvedStatus;
    }

    private boolean isOverdue(Invoice invoice) {
        return invoice.getDueDate() != null && LocalDate.now().isAfter(invoice.getDueDate());
    }
}