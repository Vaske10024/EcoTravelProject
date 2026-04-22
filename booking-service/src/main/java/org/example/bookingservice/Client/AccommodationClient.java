package org.example.bookingservice.Client;

import org.example.bookingservice.dto.response.RemoteAvailabilityResponse;
import org.example.bookingservice.dto.response.RemotePricePreviewResponse;
import org.example.bookingservice.dto.response.RemoteUnitSummaryResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@FeignClient(
        name = "accommodationServiceClient",
        url = "${clients.accommodation-service.url}",
        configuration = AccommodationClientFeignConfig.class
)
public interface AccommodationClient {

    @GetMapping("/api/internal/units/{id}/summary")
    RemoteUnitSummaryResponse getUnitSummary(@PathVariable("id") Long id);

    @GetMapping("/api/internal/units/{id}/availability")
    RemoteAvailabilityResponse checkAvailability(
            @PathVariable("id") Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    );

    @GetMapping("/api/internal/units/{id}/price-preview")
    RemotePricePreviewResponse getPricePreview(
            @PathVariable("id") Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    );
}