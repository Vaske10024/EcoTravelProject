package com.ecotravel.accommodation.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "facilities")
public class Facility {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100, unique = true)
    private String name;

    @Column(name = "extra_cost", nullable = false, precision = 10, scale = 2)
    private BigDecimal extraCost;

    public Facility() {
    }

    public Facility(String name, BigDecimal extraCost) {
        this.name = name;
        this.extraCost = extraCost;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getExtraCost() {
        return extraCost;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setExtraCost(BigDecimal extraCost) {
        this.extraCost = extraCost;
    }
}
