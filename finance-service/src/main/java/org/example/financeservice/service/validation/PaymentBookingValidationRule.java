package org.example.financeservice.service.validation;

import org.example.financeservice.exception.BusinessException;
import org.example.financeservice.exception.ExternalServiceUnavailableException;
import org.springframework.stereotype.Component;

@Component
public class PaymentBookingValidationRule implements BookingValidationRule {

    @Override
    public void validate(BookingValidationContext context) {
        if (!context.getBooking().isServiceAvailable()) {
            throw new ExternalServiceUnavailableException(context.getBooking().getMessage());
        }

        if ("CANCELLED".equalsIgnoreCase(context.getBooking().getStatus())) {
            throw new BusinessException("Placanje nije dozvoljeno za booking koji je otkazan.");
        }
    }
}