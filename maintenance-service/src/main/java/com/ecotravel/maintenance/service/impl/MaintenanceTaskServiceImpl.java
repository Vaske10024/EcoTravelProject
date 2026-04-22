package com.ecotravel.maintenance.service.impl;

import com.ecotravel.maintenance.dto.request.MaintenanceTaskCreateRequest;
import com.ecotravel.maintenance.dto.response.MaintenanceTaskResponse;
import com.ecotravel.maintenance.entity.MaintenanceTask;
import com.ecotravel.maintenance.mapper.MaintenanceMapper;
import com.ecotravel.maintenance.repository.MaintenanceTaskRepository;
import com.ecotravel.maintenance.service.MaintenanceTaskService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class MaintenanceTaskServiceImpl implements MaintenanceTaskService {

    private final MaintenanceTaskRepository taskRepository;

    public MaintenanceTaskServiceImpl(MaintenanceTaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public MaintenanceTaskResponse create(MaintenanceTaskCreateRequest request) {
        MaintenanceTask task = new MaintenanceTask(request.taskName(), request.estimatedDurationHours());
        return MaintenanceMapper.toTaskResponse(taskRepository.save(task));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MaintenanceTaskResponse> findAll() {
        return taskRepository.findAll().stream()
                .map(MaintenanceMapper::toTaskResponse)
                .toList();
    }
}
