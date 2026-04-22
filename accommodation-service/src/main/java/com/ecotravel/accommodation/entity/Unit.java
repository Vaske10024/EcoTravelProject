package com.ecotravel.accommodation.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "units")
public class Unit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "unit_type", nullable = false, length = 30)
    private UnitType unitType;

    @Column(name = "base_price_per_night", nullable = false, precision = 10, scale = 2)
    private BigDecimal basePricePerNight;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "address_id", nullable = false, unique = true)
    private Address address;

    @ManyToMany
    @JoinTable(
            name = "unit_facilities",
            joinColumns = @JoinColumn(name = "unit_id"),
            inverseJoinColumns = @JoinColumn(name = "facility_id")
    )
    private Set<Facility> facilities = new HashSet<>();

    @OneToMany(mappedBy = "unit", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PriceTier> priceTiers = new ArrayList<>();

    @OneToMany(mappedBy = "unit", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AvailabilityCalendar> availabilityBlocks = new ArrayList<>();

    public Unit() {
    }

    public Unit(String name, UnitType unitType, BigDecimal basePricePerNight, Address address) {
        this.name = name;
        this.unitType = unitType;
        this.basePricePerNight = basePricePerNight;
        this.address = address;
    }

    public void addPriceTier(PriceTier priceTier) {
        priceTiers.add(priceTier);
        priceTier.setUnit(this);
    }

    public void clearPriceTiers() {
        for (PriceTier priceTier : priceTiers) {
            priceTier.setUnit(null);
        }
        priceTiers.clear();
    }

    public void addAvailabilityBlock(AvailabilityCalendar availabilityCalendar) {
        availabilityBlocks.add(availabilityCalendar);
        availabilityCalendar.setUnit(this);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public UnitType getUnitType() {
        return unitType;
    }

    public BigDecimal getBasePricePerNight() {
        return basePricePerNight;
    }

    public Address getAddress() {
        return address;
    }

    public Set<Facility> getFacilities() {
        return facilities;
    }

    public List<PriceTier> getPriceTiers() {
        return priceTiers;
    }

    public List<AvailabilityCalendar> getAvailabilityBlocks() {
        return availabilityBlocks;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setUnitType(UnitType unitType) {
        this.unitType = unitType;
    }

    public void setBasePricePerNight(BigDecimal basePricePerNight) {
        this.basePricePerNight = basePricePerNight;
    }

    public void setAddress(Address address) {
        this.address = address;
    }

    public void setFacilities(Set<Facility> facilities) {
        this.facilities = facilities;
    }

    public void setPriceTiers(List<PriceTier> priceTiers) {
        this.priceTiers = priceTiers;
    }

    public void setAvailabilityBlocks(List<AvailabilityCalendar> availabilityBlocks) {
        this.availabilityBlocks = availabilityBlocks;
    }
}
