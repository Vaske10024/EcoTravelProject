package com.ecotravel.maintenance.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "maintenance_tasks")
public class MaintenanceTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "task_name", nullable = false, length = 120)
    private String taskName;

    @Column(name = "estimated_duration_hours", nullable = false)
    private Integer estimatedDurationHours;

    public MaintenanceTask() {
    }

    public MaintenanceTask(String taskName, Integer estimatedDurationHours) {
        this.taskName = taskName;
        this.estimatedDurationHours = estimatedDurationHours;
    }

    public Long getId() {
        return id;
    }

    public String getTaskName() {
        return taskName;
    }

    public Integer getEstimatedDurationHours() {
        return estimatedDurationHours;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setTaskName(String taskName) {
        this.taskName = taskName;
    }

    public void setEstimatedDurationHours(Integer estimatedDurationHours) {
        this.estimatedDurationHours = estimatedDurationHours;
    }
}
