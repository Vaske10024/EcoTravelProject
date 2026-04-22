package com.ecotravel.accommodation.service;

import com.ecotravel.accommodation.dto.request.FacilityCreateRequest;
import com.ecotravel.accommodation.dto.response.FacilityResponse;

import java.util.List;

public interface FacilityService {
    FacilityResponse create(FacilityCreateRequest request);
    List<FacilityResponse> findAll();
}
