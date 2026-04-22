package com.ecotravel.maintenance.repository;

import com.ecotravel.maintenance.entity.MaintenanceTask;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MaintenanceTaskRepository extends JpaRepository<MaintenanceTask, Long> {
}
