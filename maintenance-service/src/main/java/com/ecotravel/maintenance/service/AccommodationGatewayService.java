package com.ecotravel.maintenance.service;

import com.ecotravel.maintenance.client.AccommodationClient;
import com.ecotravel.maintenance.dto.response.remote.RemoteAvailabilityResponse;
import com.ecotravel.maintenance.dto.response.remote.RemotePricePreviewResponse;
import com.ecotravel.maintenance.dto.response.remote.RemoteUnitSummaryResponse;
import com.ecotravel.maintenance.exception.RemoteClientException;
import com.ecotravel.maintenance.exception.RemoteServerException;
import com.ecotravel.maintenance.exception.ResourceNotFoundException;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class AccommodationGatewayService {

    private final AccommodationClient accommodationClient;

    public AccommodationGatewayService(AccommodationClient accommodationClient) {
        this.accommodationClient = accommodationClient;
    }

    @CircuitBreaker(name = "accommodationClient", fallbackMethod = "summaryFallback")
    @Retry(name = "accommodationClient")
    public RemoteUnitSummaryResponse fetchUnitSummary(Long unitId) {
        try {
            return accommodationClient.getUnitSummary(unitId);
        } catch (RemoteClientException ex) {
            if (ex.getStatus() == HttpStatus.NOT_FOUND) {
                throw new ResourceNotFoundException("Remote unit nije pronadjen: " + unitId);
            }
            throw ex;
        }
    }

    @CircuitBreaker(name = "accommodationClient", fallbackMethod = "availabilityFallback")
    @Retry(name = "accommodationClient")
    public RemoteAvailabilityResponse fetchAvailability(Long unitId, LocalDate startDate, LocalDate endDate) {
        try {
            return accommodationClient.checkAvailability(unitId, startDate, endDate);
        } catch (RemoteClientException ex) {
            if (ex.getStatus() == HttpStatus.NOT_FOUND) {
                throw new ResourceNotFoundException("Remote unit nije pronadjen: " + unitId);
            }
            throw ex;
        }
    }

    @CircuitBreaker(name = "accommodationClient", fallbackMethod = "pricePreviewFallback")
    @Retry(name = "accommodationClient")
    public RemotePricePreviewResponse fetchPricePreview(Long unitId, LocalDate startDate, LocalDate endDate) {
        try {
            return accommodationClient.getPricePreview(unitId, startDate, endDate);
        } catch (RemoteClientException ex) {
            if (ex.getStatus() == HttpStatus.NOT_FOUND) {
                throw new ResourceNotFoundException("Remote unit nije pronadjen: " + unitId);
            }
            throw ex;
        }
    }

    public RemoteUnitSummaryResponse summaryFallback(Long unitId, Throwable throwable) {
        if (throwable instanceof ResourceNotFoundException || throwable instanceof RemoteClientException) {
            throw (RuntimeException) throwable;
        }
        return RemoteUnitSummaryResponse.fallback(unitId, buildFallbackMessage("summary", throwable));
    }

    public RemoteAvailabilityResponse availabilityFallback(Long unitId,
                                                           LocalDate startDate,
                                                           LocalDate endDate,
                                                           Throwable throwable) {
        if (throwable instanceof ResourceNotFoundException || throwable instanceof RemoteClientException) {
            throw (RuntimeException) throwable;
        }
        return RemoteAvailabilityResponse.fallback(
                unitId,
                startDate,
                endDate,
                buildFallbackMessage("availability", throwable)
        );
    }

    public RemotePricePreviewResponse pricePreviewFallback(Long unitId,
                                                           LocalDate startDate,
                                                           LocalDate endDate,
                                                           Throwable throwable) {
        if (throwable instanceof ResourceNotFoundException || throwable instanceof RemoteClientException) {
            throw (RuntimeException) throwable;
        }
        return RemotePricePreviewResponse.fallback(
                unitId,
                startDate,
                endDate,
                buildFallbackMessage("price-preview", throwable)
        );
    }

    private String buildFallbackMessage(String operation, Throwable throwable) {
        if (throwable instanceof CallNotPermittedException) {
            return "Circuit breaker je otvoren za operation=" + operation + ". Vraca se fallback odgovor.";
        }

        if (throwable instanceof RemoteServerException remoteServerException) {
            return "Remote service problem (" + remoteServerException.getStatus().value()
                    + ") za operation=" + operation + ". Vraca se fallback odgovor.";
        }

        if (throwable instanceof FeignException feignException) {
            return "Remote service problem (" + feignException.status()
                    + ") za operation=" + operation + ". Vraca se fallback odgovor.";
        }

        return "Accommodation service trenutno nije dostupan za operation="
                + operation + ". Vraca se fallback odgovor.";
    }
}