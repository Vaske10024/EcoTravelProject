package org.example.bookingservice.service.integration;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.bookingservice.Client.AccommodationClient;

import org.example.bookingservice.dto.response.RemoteAvailabilityResponse;
import org.example.bookingservice.dto.response.RemotePricePreviewResponse;
import org.example.bookingservice.dto.response.RemoteUnitSummaryResponse;
import org.example.bookingservice.exception.RemoteClientException;
import org.example.bookingservice.exception.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccommodationIntegrationFacade {

    private final AccommodationClient accommodationClient;

    @Retry(name = "accommodationServiceRead")
    @CircuitBreaker(name = "accommodationService", fallbackMethod = "getUnitSummaryFallback")
    public RemoteUnitSummaryResponse getUnitSummary(Long unitId) {
        try {
            return accommodationClient.getUnitSummary(unitId);
        } catch (RemoteClientException ex) {
            if (ex.getStatus() == HttpStatus.NOT_FOUND) {
                throw new ResourceNotFoundException("Unit sa ID " + unitId + " nije pronađen u accommodation servisu.");
            }
            throw ex;
        }
    }

    @Retry(name = "accommodationServiceRead")
    @CircuitBreaker(name = "accommodationService", fallbackMethod = "checkAvailabilityFallback")
    public RemoteAvailabilityResponse checkAvailability(Long unitId, LocalDate startDate, LocalDate endDate) {
        try {
            return accommodationClient.checkAvailability(unitId, startDate, endDate);
        } catch (RemoteClientException ex) {
            if (ex.getStatus() == HttpStatus.NOT_FOUND) {
                throw new ResourceNotFoundException("Unit sa ID " + unitId + " nije pronađen u accommodation servisu.");
            }
            throw ex;
        }
    }

    @Retry(name = "accommodationServiceRead")
    @CircuitBreaker(name = "accommodationService", fallbackMethod = "getPricePreviewFallback")
    public RemotePricePreviewResponse getPricePreview(Long unitId, LocalDate startDate, LocalDate endDate) {
        try {
            return accommodationClient.getPricePreview(unitId, startDate, endDate);
        } catch (RemoteClientException ex) {
            if (ex.getStatus() == HttpStatus.NOT_FOUND) {
                throw new ResourceNotFoundException("Unit sa ID " + unitId + " nije pronađen u accommodation servisu.");
            }
            throw ex;
        }
    }

    private RemoteUnitSummaryResponse getUnitSummaryFallback(Long unitId, Throwable ex) {
        if (ex instanceof ResourceNotFoundException || ex instanceof RemoteClientException) {
            throw (RuntimeException) ex;
        }

        log.warn("Fallback za getUnitSummary({}) zbog: {}", unitId, ex.getMessage());
        return new RemoteUnitSummaryResponse(
                unitId,
                null,
                null,
                null,
                null,
                false,
                true,
                "FALLBACK",
                "Accommodation servis je trenutno nedostupan."
        );
    }

    private RemoteAvailabilityResponse checkAvailabilityFallback(Long unitId,
                                                                 LocalDate startDate,
                                                                 LocalDate endDate,
                                                                 Throwable ex) {
        if (ex instanceof ResourceNotFoundException || ex instanceof RemoteClientException) {
            throw (RuntimeException) ex;
        }

        log.warn("Fallback za checkAvailability({}, {}, {}) zbog: {}",
                unitId, startDate, endDate, ex.getMessage());

        return new RemoteAvailabilityResponse(
                unitId,
                startDate,
                endDate,
                false,
                true,
                "FALLBACK",
                "Accommodation servis je trenutno nedostupan."
        );
    }

    private RemotePricePreviewResponse getPricePreviewFallback(Long unitId,
                                                               LocalDate startDate,
                                                               LocalDate endDate,
                                                               Throwable ex) {
        if (ex instanceof ResourceNotFoundException || ex instanceof RemoteClientException) {
            throw (RuntimeException) ex;
        }

        log.warn("Fallback za getPricePreview({}, {}, {}) zbog: {}",
                unitId, startDate, endDate, ex.getMessage());

        return new RemotePricePreviewResponse(
                unitId,
                startDate,
                endDate,
                0L,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                true,
                "FALLBACK",
                "Accommodation servis je trenutno nedostupan."
        );
    }
}