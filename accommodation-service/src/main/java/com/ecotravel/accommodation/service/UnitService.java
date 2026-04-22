package com.ecotravel.accommodation.service;

import com.ecotravel.accommodation.dto.request.AvailabilityBlockRequest;
import com.ecotravel.accommodation.dto.request.UnitCreateRequest;
import com.ecotravel.accommodation.dto.request.UnitUpdateRequest;
import com.ecotravel.accommodation.dto.response.AvailabilityBlockResponse;
import com.ecotravel.accommodation.dto.response.PriceEstimateResponse;
import com.ecotravel.accommodation.dto.response.UnitResponse;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface UnitService {
    UnitResponse create(UnitCreateRequest request);
    UnitResponse findById(Long id);
    UnitResponse update(Long id, UnitUpdateRequest request);
    void delete(Long id);
    List<UnitResponse> search(String city, String type, BigDecimal maxPrice, LocalDate availableFrom, LocalDate availableTo);
    UnitResponse addFacility(Long unitId, Long facilityId);
    AvailabilityBlockResponse addAvailabilityBlock(Long unitId, AvailabilityBlockRequest request);
    PriceEstimateResponse estimatePrice(Long unitId, LocalDate startDate, LocalDate endDate);
}
