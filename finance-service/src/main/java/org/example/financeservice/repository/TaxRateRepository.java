package org.example.financeservice.repository;

import org.example.financeservice.entity.TaxRate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaxRateRepository extends JpaRepository<TaxRate, Long> {

    boolean existsByTaxNameIgnoreCase(String taxName);

    boolean existsByTaxNameIgnoreCaseAndIdNot(String taxName, Long id);
}