package com.ecotravel.maintenance.client;

import com.ecotravel.maintenance.dto.response.remote.RemoteAvailabilityResponse;
import com.ecotravel.maintenance.dto.response.remote.RemotePricePreviewResponse;
import com.ecotravel.maintenance.dto.response.remote.RemoteUnitSummaryResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@FeignClient(
        name = "accommodationClient",
        url = "${integration.accommodation.base-url}",
        configuration = AccommodationClientFeignConfig.class
)
public interface AccommodationClient {

    @GetMapping("/api/internal/units/{id}/summary")
    RemoteUnitSummaryResponse getUnitSummary(@PathVariable("id") Long unitId);

    @GetMapping("/api/internal/units/{id}/availability")
    RemoteAvailabilityResponse checkAvailability(
            @PathVariable("id") Long unitId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    );

    @GetMapping("/api/internal/units/{id}/price-preview")
    RemotePricePreviewResponse getPricePreview(
            @PathVariable("id") Long unitId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    );
}