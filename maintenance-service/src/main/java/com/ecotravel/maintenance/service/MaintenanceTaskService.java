package com.ecotravel.maintenance.service;

import com.ecotravel.maintenance.dto.request.MaintenanceTaskCreateRequest;
import com.ecotravel.maintenance.dto.response.MaintenanceTaskResponse;

import java.util.List;

public interface MaintenanceTaskService {
    MaintenanceTaskResponse create(MaintenanceTaskCreateRequest request);
    List<MaintenanceTaskResponse> findAll();
}
