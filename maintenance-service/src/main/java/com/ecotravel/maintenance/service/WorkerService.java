package com.ecotravel.maintenance.service;

import com.ecotravel.maintenance.dto.request.WorkerCreateRequest;
import com.ecotravel.maintenance.dto.response.WorkerResponse;

import java.util.List;

public interface WorkerService {
    WorkerResponse create(WorkerCreateRequest request);
    List<WorkerResponse> findAll();
}
