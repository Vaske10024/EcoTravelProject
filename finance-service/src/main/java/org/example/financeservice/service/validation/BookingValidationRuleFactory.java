package org.example.financeservice.service.validation;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BookingValidationRuleFactory {

    private final InvoiceCreationBookingValidationRule invoiceCreationBookingValidationRule;
    private final PaymentBookingValidationRule paymentBookingValidationRule;

    public BookingValidationRule getRule(BookingValidationOperation operation) {
        return switch (operation) {
            case INVOICE_CREATION -> invoiceCreationBookingValidationRule;
            case PAYMENT_REGISTRATION -> paymentBookingValidationRule;
        };
    }
}