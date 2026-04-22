package org.example.financeservice.service;


import lombok.RequiredArgsConstructor;
import org.example.financeservice.dto.request.TaxRateRequest;
import org.example.financeservice.dto.response.TaxRateResponse;
import org.example.financeservice.entity.TaxRate;
import org.example.financeservice.exception.BusinessException;
import org.example.financeservice.exception.ResourceNotFoundException;
import org.example.financeservice.repository.InvoiceRepository;
import org.example.financeservice.repository.TaxRateRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.RoundingMode;
import java.util.List;
@Service
@RequiredArgsConstructor
public class TaxRateService {

    private final TaxRateRepository taxRateRepository;
    private final InvoiceRepository invoiceRepository;

    @Transactional
    public TaxRateResponse create(TaxRateRequest request) {
        String normalizedTaxName = normalizeTaxName(request.getTaxName());

        if (taxRateRepository.existsByTaxNameIgnoreCase(normalizedTaxName)) {
            throw new BusinessException("Poreska stopa sa tim nazivom vec postoji.");
        }

        TaxRate taxRate = TaxRate.builder()
                .taxName(normalizedTaxName)
                .percentage(request.getPercentage().setScale(2, RoundingMode.HALF_UP))
                .build();

        return toResponse(taxRateRepository.save(taxRate));
    }

    @Transactional(readOnly = true)
    public List<TaxRateResponse> getAll() {
        return taxRateRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TaxRateResponse getById(Long id) {
        return toResponse(findEntity(id));
    }

    @Transactional
    public TaxRateResponse update(Long id, TaxRateRequest request) {
        TaxRate taxRate = findEntity(id);
        String normalizedTaxName = normalizeTaxName(request.getTaxName());

        if (taxRateRepository.existsByTaxNameIgnoreCaseAndIdNot(normalizedTaxName, id)) {
            throw new BusinessException("Druga poreska stopa sa tim nazivom vec postoji.");
        }

        taxRate.setTaxName(normalizedTaxName);
        taxRate.setPercentage(request.getPercentage().setScale(2, RoundingMode.HALF_UP));

        return toResponse(taxRateRepository.save(taxRate));
    }

    @Transactional
    public void delete(Long id) {
        TaxRate taxRate = findEntity(id);

        if (invoiceRepository.existsByTaxRate_Id(id)) {
            throw new BusinessException("Poreska stopa ne moze biti obrisana jer je povezana sa racunima.");
        }

        taxRateRepository.delete(taxRate);
    }

    @Transactional(readOnly = true)
    public TaxRate findEntity(Long id) {
        return taxRateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tax rate sa ID " + id + " nije pronadjena."));
    }

    public TaxRateResponse toResponse(TaxRate taxRate) {
        return TaxRateResponse.builder()
                .id(taxRate.getId())
                .taxName(taxRate.getTaxName())
                .percentage(taxRate.getPercentage())
                .build();
    }

    private String normalizeTaxName(String value) {
        return value.trim();
    }
}
