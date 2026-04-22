package org.example.financeservice.service.validation;

import org.example.financeservice.exception.BusinessException;
import org.example.financeservice.exception.ExternalServiceUnavailableException;
import org.springframework.stereotype.Component;

@Component
public class InvoiceCreationBookingValidationRule implements BookingValidationRule {

    @Override
    public void validate(BookingValidationContext context) {
        if (!context.getBooking().isServiceAvailable()) {
            throw new ExternalServiceUnavailableException(context.getBooking().getMessage());
        }

        if ("CANCELLED".equalsIgnoreCase(context.getBooking().getStatus())) {
            throw new BusinessException("Nije dozvoljeno kreiranje racuna za otkazanu rezervaciju.");
        }

        if (context.getInvoiceSubtotal() != null
                && context.getInvoiceSubtotal().compareTo(context.getBooking().getTotalPrice()) > 0) {
            throw new BusinessException("Subtotal racuna ne sme biti veci od ukupne cene rezervacije.");
        }

        if (context.getDueDate() != null
                && context.getBooking().getEndDate() != null
                && context.getDueDate().isBefore(context.getBooking().getEndDate())) {
            throw new BusinessException("Datum dospeca ne sme biti pre kraja rezervacije.");
        }
    }
}