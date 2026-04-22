package org.example.financeservice.service;

import org.example.financeservice.entity.Invoice;
import org.example.financeservice.enums.InvoiceStatus;
import org.example.financeservice.repository.InvoiceRepository;
import org.example.financeservice.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InvoiceStatusResolverTest {

    @Mock TransactionRepository transactionRepository;
    @Mock InvoiceRepository invoiceRepository;
    @InjectMocks InvoiceStatusResolver resolver;

    @Test
    void shouldResolveOverdueWhenNothingPaidAndDueDatePassed() {
        Invoice invoice = Invoice.builder()
                .id(1L)
                .totalAmount(new BigDecimal("120.00"))
                .dueDate(LocalDate.now().minusDays(1))
                .status(InvoiceStatus.PENDING)
                .build();

        when(transactionRepository.sumAmountByInvoiceId(1L)).thenReturn(BigDecimal.ZERO);

        InvoiceStatus resolved = resolver.resolveAndPersist(invoice);

        assertThat(resolved).isEqualTo(InvoiceStatus.OVERDUE);
        verify(invoiceRepository).save(invoice);
    }

    @Test
    void shouldResolvePartiallyPaidWhenAmountExistsAndStillNotFull() {
        Invoice invoice = Invoice.builder()
                .id(2L)
                .totalAmount(new BigDecimal("200.00"))
                .dueDate(LocalDate.now().plusDays(5))
                .status(InvoiceStatus.PENDING)
                .build();

        when(transactionRepository.sumAmountByInvoiceId(2L)).thenReturn(new BigDecimal("50.00"));

        InvoiceStatus resolved = resolver.resolveAndPersist(invoice);

        assertThat(resolved).isEqualTo(InvoiceStatus.PARTIALLY_PAID);
        verify(invoiceRepository).save(invoice);
    }

    @Test
    void shouldResolvePaidWhenRemainingAmountIsZero() {
        Invoice invoice = Invoice.builder()
                .id(3L)
                .totalAmount(new BigDecimal("200.00"))
                .dueDate(LocalDate.now().plusDays(5))
                .status(InvoiceStatus.PENDING)
                .build();

        when(transactionRepository.sumAmountByInvoiceId(3L)).thenReturn(new BigDecimal("200.00"));

        InvoiceStatus resolved = resolver.resolveAndPersist(invoice);

        assertThat(resolved).isEqualTo(InvoiceStatus.PAID);
        verify(invoiceRepository).save(invoice);
    }
}