package org.example.financeservice.service.integration;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.example.financeservice.dto.response.RemoteBookingExistsResponse;
import org.example.financeservice.dto.response.RemoteBookingFinancialDetailsResponse;
import org.example.financeservice.dto.response.RemoteBookingSummaryResponse;
import org.example.financeservice.exception.RemoteClientException;
import org.example.financeservice.exception.ResourceNotFoundException;
import org.example.financeservice.feign.BookingClient;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingIntegrationFacade {

    private final BookingClient bookingClient;

    @Retry(name = "bookingServiceRead")
    @CircuitBreaker(name = "bookingService", fallbackMethod = "getBookingSummaryFallback")
    public RemoteBookingSummaryResponse getBookingSummary(Long bookingId) {
        try {
            return bookingClient.getBookingSummary(bookingId);
        } catch (RemoteClientException ex) {
            if (ex.getStatus() == HttpStatus.NOT_FOUND) {
                throw new ResourceNotFoundException("Booking sa ID " + bookingId + " nije pronadjen u booking servisu.");
            }
            throw ex;
        }
    }

    @Retry(name = "bookingServiceRead")
    @CircuitBreaker(name = "bookingService", fallbackMethod = "getBookingFinancialDetailsFallback")
    public RemoteBookingFinancialDetailsResponse getBookingFinancialDetails(Long bookingId) {
        try {
            return bookingClient.getBookingFinancialDetails(bookingId);
        } catch (RemoteClientException ex) {
            if (ex.getStatus() == HttpStatus.NOT_FOUND) {
                throw new ResourceNotFoundException("Booking sa ID " + bookingId + " nije pronadjen u booking servisu.");
            }
            throw ex;
        }
    }

    @Retry(name = "bookingServiceRead")
    @CircuitBreaker(name = "bookingService", fallbackMethod = "existsBookingFallback")
    public RemoteBookingExistsResponse existsBooking(Long bookingId) {
        return bookingClient.existsBooking(bookingId);
    }

    private RemoteBookingSummaryResponse getBookingSummaryFallback(Long bookingId, Throwable ex) {
        if (ex instanceof ResourceNotFoundException resourceNotFoundException) {
            throw resourceNotFoundException;
        }
        if (ex instanceof RemoteClientException remoteClientException) {
            throw remoteClientException;
        }

        log.warn("Fallback za getBookingSummary({}) zbog: {}", bookingId, ex.getMessage());

        return RemoteBookingSummaryResponse.builder()
                .bookingId(bookingId)
                .guestId(null)
                .guestFullName("Nedostupno")
                .unitId(null)
                .status("UNKNOWN")
                .serviceAvailable(false)
                .message("Booking servis je trenutno nedostupan ili je osigurac otvoren. Aktiviran je fallback odgovor.")
                .build();
    }

    private RemoteBookingFinancialDetailsResponse getBookingFinancialDetailsFallback(Long bookingId, Throwable ex) {
        if (ex instanceof ResourceNotFoundException resourceNotFoundException) {
            throw resourceNotFoundException;
        }
        if (ex instanceof RemoteClientException remoteClientException) {
            throw remoteClientException;
        }

        log.warn("Fallback za getBookingFinancialDetails({}) zbog: {}", bookingId, ex.getMessage());

        return RemoteBookingFinancialDetailsResponse.builder()
                .bookingId(bookingId)
                .guestId(null)
                .unitId(null)
                .startDate(null)
                .endDate(null)
                .totalPrice(null)
                .status("UNKNOWN")
                .serviceAvailable(false)
                .message("Booking servis je trenutno nedostupan ili je osigurac otvoren. Aktiviran je fallback odgovor.")
                .build();
    }

    private RemoteBookingExistsResponse existsBookingFallback(Long bookingId, Throwable ex) {
        if (ex instanceof ResourceNotFoundException resourceNotFoundException) {
            throw resourceNotFoundException;
        }
        if (ex instanceof RemoteClientException remoteClientException) {
            throw remoteClientException;
        }

        log.warn("Fallback za existsBooking({}) zbog: {}", bookingId, ex.getMessage());

        return RemoteBookingExistsResponse.builder()
                .bookingId(bookingId)
                .exists(false)
                .serviceAvailable(false)
                .message("Booking servis je trenutno nedostupan ili je osigurac otvoren. Aktiviran je fallback odgovor.")
                .build();
    }
}