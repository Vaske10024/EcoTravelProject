package com.ecotravel.maintenance.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "work_orders")
public class WorkOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "unit_id", nullable = false)
    private Long unitId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "worker_id", nullable = false)
    private Worker worker;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id", nullable = false)
    private MaintenanceTask task;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private WorkOrderStatus status;

    @Column(name = "scheduled_for", nullable = false)
    private LocalDateTime scheduledFor;

    @Column(name = "completion_date")
    private LocalDateTime completionDate;

    @Column(length = 255)
    private String notes;

    public WorkOrder() {
    }

    public WorkOrder(Long unitId, Worker worker, MaintenanceTask task, WorkOrderStatus status, LocalDateTime scheduledFor, String notes) {
        this.unitId = unitId;
        this.worker = worker;
        this.task = task;
        this.status = status;
        this.scheduledFor = scheduledFor;
        this.notes = notes;
    }

    public Long getId() {
        return id;
    }

    public Long getUnitId() {
        return unitId;
    }

    public Worker getWorker() {
        return worker;
    }

    public MaintenanceTask getTask() {
        return task;
    }

    public WorkOrderStatus getStatus() {
        return status;
    }

    public LocalDateTime getScheduledFor() {
        return scheduledFor;
    }

    public LocalDateTime getCompletionDate() {
        return completionDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setUnitId(Long unitId) {
        this.unitId = unitId;
    }

    public void setWorker(Worker worker) {
        this.worker = worker;
    }

    public void setTask(MaintenanceTask task) {
        this.task = task;
    }

    public void setStatus(WorkOrderStatus status) {
        this.status = status;
    }

    public void setScheduledFor(LocalDateTime scheduledFor) {
        this.scheduledFor = scheduledFor;
    }

    public void setCompletionDate(LocalDateTime completionDate) {
        this.completionDate = completionDate;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
