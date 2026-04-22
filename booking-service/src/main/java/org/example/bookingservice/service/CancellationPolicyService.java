package org.example.bookingservice.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.bookingservice.dto.request.CancellationPolicyRequest;
import org.example.bookingservice.dto.response.CancellationPolicyResponse;
import org.example.bookingservice.entity.CancellationPolicy;
import org.example.bookingservice.exception.BusinessException;
import org.example.bookingservice.exception.ResourceNotFoundException;
import org.example.bookingservice.repository.BookingRepository;
import org.example.bookingservice.repository.CancellationPolicyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CancellationPolicyService {

    private final CancellationPolicyRepository cancellationPolicyRepository;
    private final BookingRepository bookingRepository;

    @Transactional
    public CancellationPolicyResponse create(CancellationPolicyRequest request) {
        String normalizedPolicyName = normalizePolicyName(request.getPolicyName());

        if (cancellationPolicyRepository.existsByPolicyNameIgnoreCase(normalizedPolicyName)) {
            throw new BusinessException("Politika sa tim nazivom vec postoji.");
        }

        CancellationPolicy policy = CancellationPolicy.builder()
                .policyName(normalizedPolicyName)
                .refundPercentage(request.getRefundPercentage())
                .build();

        return toResponse(cancellationPolicyRepository.save(policy));
    }

    @Transactional(readOnly = true)
    public List<CancellationPolicyResponse> getAll() {
        return cancellationPolicyRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CancellationPolicyResponse getById(Long id) {
        return toResponse(findEntity(id));
    }

    @Transactional
    public CancellationPolicyResponse update(Long id, CancellationPolicyRequest request) {
        CancellationPolicy policy = findEntity(id);
        String normalizedPolicyName = normalizePolicyName(request.getPolicyName());

        if (cancellationPolicyRepository.existsByPolicyNameIgnoreCaseAndIdNot(normalizedPolicyName, id)) {
            throw new BusinessException("Druga politika sa tim nazivom vec postoji.");
        }

        policy.setPolicyName(normalizedPolicyName);
        policy.setRefundPercentage(request.getRefundPercentage());

        return toResponse(cancellationPolicyRepository.save(policy));
    }

    @Transactional
    public void delete(Long id) {
        CancellationPolicy policy = findEntity(id);

        if (bookingRepository.existsByCancellationPolicy_Id(id)) {
            throw new BusinessException("Politika otkazivanja ne moze biti obrisana jer je koriste rezervacije.");
        }

        cancellationPolicyRepository.delete(policy);
    }

    @Transactional(readOnly = true)
    public CancellationPolicy findEntity(Long id) {
        return cancellationPolicyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cancellation policy sa ID " + id + " nije pronadjena."));
    }

    public CancellationPolicyResponse toResponse(CancellationPolicy policy) {
        return CancellationPolicyResponse.builder()
                .id(policy.getId())
                .policyName(policy.getPolicyName())
                .refundPercentage(policy.getRefundPercentage())
                .build();
    }

    private String normalizePolicyName(String value) {
        return value.trim();
    }
}