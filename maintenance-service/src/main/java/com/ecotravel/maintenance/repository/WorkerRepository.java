package com.ecotravel.maintenance.repository;

import com.ecotravel.maintenance.entity.Worker;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkerRepository extends JpaRepository<Worker, Long> {
}
