package com.ecotravel.accommodation.repository;

import com.ecotravel.accommodation.entity.Unit;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UnitRepository extends JpaRepository<Unit, Long> {

    @Override
    @EntityGraph(attributePaths = {"address", "facilities", "priceTiers", "availabilityBlocks"})
    Optional<Unit> findById(Long id);
}
