package com.ecotravel.maintenance.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "maintenance_logs")
public class MaintenanceLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "work_order_id", nullable = false)
    private Long workOrderId;

    @Column(name = "unit_id", nullable = false)
    private Long unitId;

    @Column(name = "task_performed", nullable = false, length = 120)
    private String taskPerformed;

    @Column(name = "worker_name", nullable = false, length = 150)
    private String workerName;

    @Column(name = "completed_at", nullable = false)
    private LocalDateTime completedAt;

    @Column(length = 255)
    private String notes;

    public MaintenanceLog() {
    }

    public MaintenanceLog(Long workOrderId, Long unitId, String taskPerformed, String workerName, LocalDateTime completedAt, String notes) {
        this.workOrderId = workOrderId;
        this.unitId = unitId;
        this.taskPerformed = taskPerformed;
        this.workerName = workerName;
        this.completedAt = completedAt;
        this.notes = notes;
    }

    public Long getId() {
        return id;
    }

    public Long getWorkOrderId() {
        return workOrderId;
    }

    public Long getUnitId() {
        return unitId;
    }

    public String getTaskPerformed() {
        return taskPerformed;
    }

    public String getWorkerName() {
        return workerName;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public String getNotes() {
        return notes;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setWorkOrderId(Long workOrderId) {
        this.workOrderId = workOrderId;
    }

    public void setUnitId(Long unitId) {
        this.unitId = unitId;
    }

    public void setTaskPerformed(String taskPerformed) {
        this.taskPerformed = taskPerformed;
    }

    public void setWorkerName(String workerName) {
        this.workerName = workerName;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

}
