package org.example.financeservice.repository;

import org.example.financeservice.entity.PaymentMethod;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentMethodRepository extends JpaRepository<PaymentMethod, Long> {

    boolean existsByMethodNameIgnoreCase(String methodName);

    boolean existsByMethodNameIgnoreCaseAndIdNot(String methodName, Long id);

    List<PaymentMethod> findByActive(boolean active);
}