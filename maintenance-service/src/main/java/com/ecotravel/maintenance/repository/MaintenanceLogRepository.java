package com.ecotravel.maintenance.repository;

import com.ecotravel.maintenance.entity.MaintenanceLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MaintenanceLogRepository extends JpaRepository<MaintenanceLog, Long> {
    List<MaintenanceLog> findByUnitIdOrderByCompletedAtDesc(Long unitId);
}
