package com.ecotravel.accommodation.entity;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "availability_calendar")
public class AvailabilityCalendar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(length = 255)
    private String reason;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unit_id", nullable = false)
    private Unit unit;

    public AvailabilityCalendar() {
    }

    public AvailabilityCalendar(LocalDate startDate, LocalDate endDate, String reason, Unit unit) {
        this.startDate = startDate;
        this.endDate = endDate;
        this.reason = reason;
        this.unit = unit;
    }

    public Long getId() {
        return id;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public String getReason() {
        return reason;
    }

    public Unit getUnit() {
        return unit;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public void setUnit(Unit unit) {
        this.unit = unit;
    }
}
