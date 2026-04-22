package org.example.financeservice.service;


import lombok.RequiredArgsConstructor;
import org.example.financeservice.dto.request.PaymentMethodRequest;
import org.example.financeservice.dto.request.PaymentMethodStatusUpdateRequest;
import org.example.financeservice.dto.response.PaymentMethodResponse;
import org.example.financeservice.entity.PaymentMethod;
import org.example.financeservice.exception.BusinessException;
import org.example.financeservice.exception.ResourceNotFoundException;
import org.example.financeservice.repository.PaymentMethodRepository;
import org.example.financeservice.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentMethodService {

    private final PaymentMethodRepository paymentMethodRepository;
    private final TransactionRepository transactionRepository;

    @Transactional
    public PaymentMethodResponse create(PaymentMethodRequest request) {
        String normalizedMethodName = normalizeMethodName(request.getMethodName());

        if (paymentMethodRepository.existsByMethodNameIgnoreCase(normalizedMethodName)) {
            throw new BusinessException("Metoda placanja sa tim nazivom vec postoji.");
        }

        PaymentMethod paymentMethod = PaymentMethod.builder()
                .methodName(normalizedMethodName)
                .active(true)
                .build();

        return toResponse(paymentMethodRepository.save(paymentMethod));
    }

    @Transactional(readOnly = true)
    public List<PaymentMethodResponse> getAll(Boolean activeOnly) {
        List<PaymentMethod> methods = activeOnly == null
                ? paymentMethodRepository.findAll()
                : paymentMethodRepository.findByActive(activeOnly);

        return methods.stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PaymentMethodResponse getById(Long id) {
        return toResponse(findEntity(id));
    }

    @Transactional
    public PaymentMethodResponse update(Long id, PaymentMethodRequest request) {
        PaymentMethod paymentMethod = findEntity(id);
        String normalizedMethodName = normalizeMethodName(request.getMethodName());

        if (paymentMethodRepository.existsByMethodNameIgnoreCaseAndIdNot(normalizedMethodName, id)) {
            throw new BusinessException("Druga metoda placanja sa tim nazivom vec postoji.");
        }

        paymentMethod.setMethodName(normalizedMethodName);

        return toResponse(paymentMethodRepository.save(paymentMethod));
    }

    @Transactional
    public PaymentMethodResponse updateStatus(Long id, PaymentMethodStatusUpdateRequest request) {
        PaymentMethod paymentMethod = findEntity(id);
        paymentMethod.setActive(request.getActive());
        return toResponse(paymentMethodRepository.save(paymentMethod));
    }

    @Transactional
    public void delete(Long id) {
        PaymentMethod paymentMethod = findEntity(id);

        if (transactionRepository.existsByPaymentMethod_Id(id)) {
            throw new BusinessException("Metoda placanja ne moze biti obrisana jer je povezana sa transakcijama.");
        }

        paymentMethodRepository.delete(paymentMethod);
    }

    @Transactional(readOnly = true)
    public PaymentMethod findEntity(Long id) {
        return paymentMethodRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment method sa ID " + id + " nije pronadjena."));
    }

    private PaymentMethodResponse toResponse(PaymentMethod paymentMethod) {
        return PaymentMethodResponse.builder()
                .id(paymentMethod.getId())
                .methodName(paymentMethod.getMethodName())
                .active(paymentMethod.isActive())
                .build();
    }

    private String normalizeMethodName(String value) {
        return value.trim();
    }
}
