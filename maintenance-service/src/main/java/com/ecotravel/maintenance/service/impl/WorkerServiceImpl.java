package com.ecotravel.maintenance.service.impl;

import com.ecotravel.maintenance.dto.request.WorkerCreateRequest;
import com.ecotravel.maintenance.dto.response.WorkerResponse;
import com.ecotravel.maintenance.entity.Worker;
import com.ecotravel.maintenance.mapper.MaintenanceMapper;
import com.ecotravel.maintenance.repository.WorkerRepository;
import com.ecotravel.maintenance.service.WorkerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class WorkerServiceImpl implements WorkerService {

    private final WorkerRepository workerRepository;

    public WorkerServiceImpl(WorkerRepository workerRepository) {
        this.workerRepository = workerRepository;
    }

    @Override
    public WorkerResponse create(WorkerCreateRequest request) {
        Worker worker = new Worker(request.firstName(), request.lastName(), request.speciality());
        return MaintenanceMapper.toWorkerResponse(workerRepository.save(worker));
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkerResponse> findAll() {
        return workerRepository.findAll().stream()
                .map(MaintenanceMapper::toWorkerResponse)
                .toList();
    }
}
