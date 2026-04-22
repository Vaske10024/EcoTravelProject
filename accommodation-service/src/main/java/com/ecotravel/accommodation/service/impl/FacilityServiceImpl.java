package com.ecotravel.accommodation.service.impl;

import com.ecotravel.accommodation.dto.request.FacilityCreateRequest;
import com.ecotravel.accommodation.dto.response.FacilityResponse;
import com.ecotravel.accommodation.entity.Facility;
import com.ecotravel.accommodation.exception.BusinessRuleException;
import com.ecotravel.accommodation.mapper.AccommodationMapper;
import com.ecotravel.accommodation.repository.FacilityRepository;
import com.ecotravel.accommodation.service.FacilityService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class FacilityServiceImpl implements FacilityService {

    private final FacilityRepository facilityRepository;

    public FacilityServiceImpl(FacilityRepository facilityRepository) {
        this.facilityRepository = facilityRepository;
    }

    @Override
    public FacilityResponse create(FacilityCreateRequest request) {
        facilityRepository.findByNameIgnoreCase(request.name())
                .ifPresent(facility -> {
                    throw new BusinessRuleException("Facility sa tim nazivom već postoji.");
                });

        Facility facility = new Facility(request.name(), request.extraCost());
        return AccommodationMapper.toFacilityResponse(facilityRepository.save(facility));
    }

    @Override
    @Transactional(readOnly = true)
    public List<FacilityResponse> findAll() {
        return facilityRepository.findAll()
                .stream()
                .map(AccommodationMapper::toFacilityResponse)
                .toList();
    }
}
