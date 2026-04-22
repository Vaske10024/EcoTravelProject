package com.ecotravel.accommodation.service;

import com.ecotravel.accommodation.dto.response.integration.RemoteAvailabilityResponse;
import com.ecotravel.accommodation.dto.response.integration.RemotePricePreviewResponse;
import com.ecotravel.accommodation.dto.response.integration.RemoteUnitSummaryResponse;

import java.time.LocalDate;

public interface IntegrationUnitService {
    RemoteUnitSummaryResponse getUnitSummary(Long unitId);
    RemoteAvailabilityResponse checkAvailability(Long unitId, LocalDate startDate, LocalDate endDate);
    RemotePricePreviewResponse getPricePreview(Long unitId, LocalDate startDate, LocalDate endDate);
}
