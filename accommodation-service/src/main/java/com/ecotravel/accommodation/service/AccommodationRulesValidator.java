package com.ecotravel.accommodation.service;

import com.ecotravel.accommodation.dto.request.PriceTierRequest;
import com.ecotravel.accommodation.entity.Unit;
import com.ecotravel.accommodation.exception.BusinessRuleException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
public class AccommodationRulesValidator {

    public void validateStayRange(LocalDate startDate, LocalDate endDate, String context) {
        if (startDate == null || endDate == null) {
            throw new BusinessRuleException(context + ": početni i krajnji datum su obavezni.");
        }
        if (!endDate.isAfter(startDate)) {
            throw new BusinessRuleException(context + ": krajnji datum mora biti posle početnog.");
        }
    }

    public void validatePriceTierRequests(List<PriceTierRequest> priceTiers) {
        if (priceTiers == null || priceTiers.isEmpty()) {
            return;
        }

        List<PriceTierRequest> sorted = priceTiers.stream()
                .sorted(Comparator.comparing(PriceTierRequest::startDate)
                        .thenComparing(PriceTierRequest::endDate))
                .toList();

        for (PriceTierRequest tier : sorted) {
            if (tier.startDate() == null || tier.endDate() == null) {
                throw new BusinessRuleException("Svaki price tier mora imati oba datuma.");
            }
            if (tier.endDate().isBefore(tier.startDate())) {
                throw new BusinessRuleException(
                        "Price tier '" + tier.name() + "' ima neispravan period."
                );
            }
        }

        for (int i = 1; i < sorted.size(); i++) {
            PriceTierRequest previous = sorted.get(i - 1);
            PriceTierRequest current = sorted.get(i);

            // PriceTier u tvom kodu tretira endDate kao uključen datum,
            // pa isti dan ne sme da pripada dvema sezonskim cenama.
            if (!current.startDate().isAfter(previous.endDate())) {
                throw new BusinessRuleException(
                        "Price tier periodi ne smeju da se preklapaju: '"
                                + previous.name() + "' i '" + current.name() + "'."
                );
            }
        }
    }

    public void validateAvailabilityBlock(Unit unit, LocalDate startDate, LocalDate endDate) {
        validateStayRange(startDate, endDate, "Blokirani period");

        boolean overlaps = unit.getAvailabilityBlocks().stream()
                .anyMatch(block -> datesOverlap(
                        startDate,
                        endDate,
                        block.getStartDate(),
                        block.getEndDate()
                ));

        if (overlaps) {
            throw new BusinessRuleException("Termin se preklapa sa postojećim blokiranim periodom.");
        }
    }

    public boolean datesOverlap(LocalDate startDate1, LocalDate endDate1,
                                LocalDate startDate2, LocalDate endDate2) {
        return startDate1.isBefore(endDate2) && endDate1.isAfter(startDate2);
    }
}