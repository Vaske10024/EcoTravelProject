package org.example.financeservice.service;


import lombok.RequiredArgsConstructor;
import org.example.financeservice.dto.request.TransactionCreateRequest;
import org.example.financeservice.dto.response.InvoiceResponse;
import org.example.financeservice.dto.response.RemoteBookingFinancialDetailsResponse;
import org.example.financeservice.entity.Invoice;
import org.example.financeservice.entity.PaymentMethod;
import org.example.financeservice.entity.Transaction;
import org.example.financeservice.enums.InvoiceStatus;
import org.example.financeservice.exception.BusinessException;
import org.example.financeservice.repository.TransactionRepository;
import org.example.financeservice.service.validation.BookingValidationContext;
import org.example.financeservice.service.validation.BookingValidationOperation;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.example.financeservice.service.integration.BookingIntegrationFacade;

import org.example.financeservice.service.validation.BookingValidationRuleFactory;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final InvoiceService invoiceService;
    private final PaymentMethodService paymentMethodService;
    private final BookingIntegrationFacade bookingIntegrationFacade;
    private final BookingValidationRuleFactory bookingValidationRuleFactory;

    @Transactional
    public InvoiceResponse createTransaction(Long invoiceId, TransactionCreateRequest request) {

        Invoice invoice = invoiceService.findEntity(invoiceId);

        if (invoice.getStatus() == InvoiceStatus.PAID) {
            throw new BusinessException("Račun je već u potpunosti plaćen.");
        }

        if (invoice.getStatus() == InvoiceStatus.CANCELLED) {
            throw new BusinessException("Nije dozvoljeno placanje otkazanog racuna.");
        }

        RemoteBookingFinancialDetailsResponse bookingDetails =
                bookingIntegrationFacade.getBookingFinancialDetails(invoice.getBookingId());

        bookingValidationRuleFactory.getRule(BookingValidationOperation.PAYMENT_REGISTRATION)
                .validate(BookingValidationContext.builder()
                        .booking(bookingDetails)
                        .paymentAmount(request.getAmount())
                        .build());

        PaymentMethod paymentMethod = paymentMethodService.findEntity(request.getPaymentMethodId());

        if (!paymentMethod.isActive()) {
            throw new BusinessException("Izabrana metoda placanja nije aktivna.");
        }

        String externalId = null;
        if (request.getExternalTransactionId() != null && !request.getExternalTransactionId().isBlank()) {
            externalId = request.getExternalTransactionId().trim();
            if (transactionRepository.existsByExternalTransactionIdIgnoreCase(externalId)) {
                throw new BusinessException("Prosledjeni eksterni ID transakcije vec postoji.");
            }
        }

        BigDecimal alreadyPaid = transactionRepository.sumAmountByInvoiceId(invoiceId);
        alreadyPaid = alreadyPaid == null ? BigDecimal.ZERO : alreadyPaid;

        BigDecimal remainingAmount = invoice.getTotalAmount().subtract(alreadyPaid);

        if (request.getAmount().compareTo(remainingAmount) > 0) {
            throw new BusinessException("Iznos transakcije prelazi preostali dug po racunu.");
        }

        Transaction transaction = Transaction.builder()
                .invoice(invoice)
                .paymentMethod(paymentMethod)
                .amount(request.getAmount().setScale(2, RoundingMode.HALF_UP))
                .transactionDate(LocalDateTime.now())
                .externalTransactionId(externalId)
                .build();

        transactionRepository.save(transaction);
        invoiceService.syncInvoiceStatusAfterPayment(invoice);

        return invoiceService.getById(invoiceId);
    }
}
