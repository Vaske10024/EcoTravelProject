package org.example.financeservice.service;

import lombok.RequiredArgsConstructor;
import org.example.financeservice.dto.request.InvoiceCreateRequest;
import org.example.financeservice.dto.request.InvoiceUpdateRequest;
import org.example.financeservice.dto.response.*;
import org.example.financeservice.entity.Invoice;
import org.example.financeservice.entity.TaxRate;
import org.example.financeservice.entity.Transaction;
import org.example.financeservice.enums.InvoiceStatus;
import org.example.financeservice.exception.BusinessException;
import org.example.financeservice.exception.ExternalServiceUnavailableException;
import org.example.financeservice.exception.ResourceNotFoundException;
import org.example.financeservice.repository.InvoiceRepository;
import org.example.financeservice.repository.TransactionRepository;
import org.example.financeservice.service.integration.BookingIntegrationFacade;
import org.example.financeservice.service.validation.BookingValidationContext;
import org.example.financeservice.service.validation.BookingValidationOperation;
import org.example.financeservice.service.validation.BookingValidationRuleFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final TransactionRepository transactionRepository;
    private final TaxRateService taxRateService;
    private final InvoiceStatusResolver invoiceStatusResolver;
    private final BookingIntegrationFacade bookingIntegrationFacade;
    private final BookingValidationRuleFactory bookingValidationRuleFactory;

    @Transactional
    public InvoiceResponse update(Long id, InvoiceUpdateRequest request) {
        Invoice invoice = findEntity(id);
        ensureInvoiceMutable(invoice);

        RemoteBookingFinancialDetailsResponse bookingDetails =
                bookingIntegrationFacade.getBookingFinancialDetails(invoice.getBookingId());

        bookingValidationRuleFactory.getRule(BookingValidationOperation.INVOICE_CREATION)
                .validate(BookingValidationContext.builder()
                        .booking(bookingDetails)
                        .invoiceSubtotal(request.getSubtotal())
                        .dueDate(request.getDueDate())
                        .build());

        TaxRate taxRate = taxRateService.findEntity(request.getTaxRateId());

        invoice.setTaxRate(taxRate);
        invoice.setSubtotal(request.getSubtotal().setScale(2, RoundingMode.HALF_UP));
        invoice.setDueDate(request.getDueDate());
        invoice.setTotalAmount(calculateTotalAmount(request.getSubtotal(), taxRate.getPercentage()));

        refreshOverdueStatusInMemory(invoice);

        Invoice saved = invoiceRepository.save(invoice);
        RemoteBookingSummaryResponse bookingSummary = bookingIntegrationFacade.getBookingSummary(saved.getBookingId());

        return toResponse(saved, bookingSummary);
    }

    @Transactional
    public void delete(Long id) {
        Invoice invoice = findEntity(id);

        if (transactionRepository.existsByInvoice_Id(id)) {
            throw new BusinessException("Racun sa evidentiranim transakcijama ne moze biti obrisan.");
        }

        if (invoice.getStatus() == InvoiceStatus.PAID) {
            throw new BusinessException("Placeni racun ne moze biti obrisan.");
        }

        invoiceRepository.delete(invoice);
    }

    private void ensureInvoiceMutable(Invoice invoice) {
        if (invoice.getStatus() == InvoiceStatus.PAID) {
            throw new BusinessException("Placeni racun ne moze da se menja.");
        }

        if (invoice.getStatus() == InvoiceStatus.CANCELLED) {
            throw new BusinessException("Otkazani racun ne moze da se menja.");
        }

        if (transactionRepository.existsByInvoice_Id(invoice.getId())) {
            throw new BusinessException("Racun sa evidentiranim transakcijama ne moze da se menja.");
        }
    }



    @Transactional
    public InvoiceResponse create(InvoiceCreateRequest request) {
        RemoteBookingExistsResponse existsResponse = bookingIntegrationFacade.existsBooking(request.getBookingId());

        if (!existsResponse.isServiceAvailable()) {
            throw new ExternalServiceUnavailableException(existsResponse.getMessage());
        }

        if (!existsResponse.isExists()) {
            throw new ResourceNotFoundException("Booking sa ID " + request.getBookingId() + " nije pronadjen.");
        }

        RemoteBookingFinancialDetailsResponse bookingDetails =
                bookingIntegrationFacade.getBookingFinancialDetails(request.getBookingId());

        bookingValidationRuleFactory.getRule(BookingValidationOperation.INVOICE_CREATION)
                .validate(BookingValidationContext.builder()
                        .booking(bookingDetails)
                        .invoiceSubtotal(request.getSubtotal())
                        .dueDate(request.getDueDate())
                        .build());

        TaxRate taxRate = taxRateService.findEntity(request.getTaxRateId());
        BigDecimal totalAmount = calculateTotalAmount(request.getSubtotal(), taxRate.getPercentage());

        Invoice invoice = Invoice.builder()
                .bookingId(request.getBookingId())
                .taxRate(taxRate)
                .subtotal(request.getSubtotal().setScale(2, RoundingMode.HALF_UP))
                .totalAmount(totalAmount)
                .dueDate(request.getDueDate())
                .status(InvoiceStatus.PENDING)
                .build();

        Invoice saved = invoiceRepository.save(invoice);
        RemoteBookingSummaryResponse bookingSummary = bookingIntegrationFacade.getBookingSummary(saved.getBookingId());

        return toResponse(saved, bookingSummary);
    }

    @Transactional
    public List<InvoiceResponse> getAll(Long bookingId, InvoiceStatus status) {
        syncDerivedStatuses();

        List<Invoice> invoices = invoiceRepository.findAllByFilters(bookingId, status);
        return invoices.stream()
                .map(invoice -> toResponse(
                        invoice,
                        bookingIntegrationFacade.getBookingSummary(invoice.getBookingId())
                ))
                .toList();
    }

    @Transactional
    public InvoiceResponse getById(Long id) {
        Invoice invoice = findEntity(id);
        invoiceStatusResolver.resolveAndPersist(invoice);

        RemoteBookingSummaryResponse bookingSummary =
                bookingIntegrationFacade.getBookingSummary(invoice.getBookingId());

        return toResponse(invoice, bookingSummary);
    }

    @Transactional(readOnly = true)
    public Invoice findEntity(Long id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice sa ID " + id + " nije pronadjena."));
    }

    @Transactional
    public InvoiceBalanceResponse getBalance(Long invoiceId) {
        Invoice invoice = findEntity(invoiceId);
        invoiceStatusResolver.resolveAndPersist(invoice);

        BigDecimal paidAmount = getPaidAmount(invoice.getId());
        BigDecimal remainingAmount = invoice.getTotalAmount().subtract(paidAmount).max(BigDecimal.ZERO);

        RemoteBookingSummaryResponse bookingSummary =
                bookingIntegrationFacade.getBookingSummary(invoice.getBookingId());

        return InvoiceBalanceResponse.builder()
                .invoiceId(invoice.getId())
                .bookingSummary(bookingSummary)
                .status(invoice.getStatus())
                .totalAmount(invoice.getTotalAmount())
                .paidAmount(paidAmount)
                .remainingAmount(remainingAmount)
                .build();
    }

    @Transactional
    public void syncInvoiceStatusAfterPayment(Invoice invoice) {
        invoiceStatusResolver.resolveAndPersist(invoice);
    }



    private void syncDerivedStatuses() {
        invoiceRepository.findAllActiveForStatusSync()
                .forEach(invoiceStatusResolver::resolveAndPersist);
    }


    private BigDecimal calculateTotalAmount(BigDecimal subtotal, BigDecimal taxPercentage) {
        BigDecimal taxMultiplier = taxPercentage.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
        BigDecimal taxAmount = subtotal.multiply(taxMultiplier);
        return subtotal.add(taxAmount).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal getPaidAmount(Long invoiceId) {
        BigDecimal total = transactionRepository.sumAmountByInvoiceId(invoiceId);
        return total == null ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP) : total.setScale(2, RoundingMode.HALF_UP);
    }

    private boolean isOverdue(Invoice invoice) {
        LocalDate dueDate = invoice.getDueDate();
        return dueDate != null && LocalDate.now().isAfter(dueDate);
    }

    private void refreshOverdueStatusInMemory(Invoice invoice) {
        if (invoice.getStatus() == InvoiceStatus.PAID || invoice.getStatus() == InvoiceStatus.CANCELLED) {
            return;
        }

        BigDecimal paidAmount = getPaidAmount(invoice.getId());
        BigDecimal remainingAmount = invoice.getTotalAmount().subtract(paidAmount);

        if (remainingAmount.compareTo(BigDecimal.ZERO) <= 0) {
            invoice.setStatus(InvoiceStatus.PAID);
        } else if (paidAmount.compareTo(BigDecimal.ZERO) > 0) {
            invoice.setStatus(isOverdue(invoice) ? InvoiceStatus.OVERDUE : InvoiceStatus.PARTIALLY_PAID);
        } else {
            invoice.setStatus(isOverdue(invoice) ? InvoiceStatus.OVERDUE : InvoiceStatus.PENDING);
        }
    }

    private InvoiceResponse toResponse(Invoice invoice, RemoteBookingSummaryResponse bookingSummary) {
        TaxRateResponse taxRateResponse = TaxRateResponse.builder()
                .id(invoice.getTaxRate().getId())
                .taxName(invoice.getTaxRate().getTaxName())
                .percentage(invoice.getTaxRate().getPercentage())
                .build();

        List<TransactionResponse> transactionResponses = transactionRepository
                .findByInvoiceIdOrderByTransactionDateDesc(invoice.getId())
                .stream()
                .map(this::mapTransaction)
                .toList();

        BigDecimal paidAmount = getPaidAmount(invoice.getId());
        BigDecimal remainingAmount = invoice.getTotalAmount().subtract(paidAmount).max(BigDecimal.ZERO);

        return InvoiceResponse.builder()
                .id(invoice.getId())
                .bookingId(invoice.getBookingId())
                .bookingSummary(bookingSummary)
                .taxRate(taxRateResponse)
                .subtotal(invoice.getSubtotal())
                .totalAmount(invoice.getTotalAmount())
                .dueDate(invoice.getDueDate())
                .status(invoice.getStatus())
                .paidAmount(paidAmount)
                .remainingAmount(remainingAmount)
                .transactions(transactionResponses)
                .build();
    }

    private TransactionResponse mapTransaction(Transaction transaction) {
        return TransactionResponse.builder()
                .id(transaction.getId())
                .paymentMethodId(transaction.getPaymentMethod().getId())
                .paymentMethodName(transaction.getPaymentMethod().getMethodName())
                .amount(transaction.getAmount())
                .transactionDate(transaction.getTransactionDate())
                .externalTransactionId(transaction.getExternalTransactionId())
                .build();
    }
}
