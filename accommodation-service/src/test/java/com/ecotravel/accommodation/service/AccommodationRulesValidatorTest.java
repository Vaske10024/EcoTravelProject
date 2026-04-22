package com.ecotravel.accommodation.service;

import com.ecotravel.accommodation.dto.request.PriceTierRequest;
import com.ecotravel.accommodation.entity.AvailabilityCalendar;
import com.ecotravel.accommodation.entity.Unit;
import com.ecotravel.accommodation.exception.BusinessRuleException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

class AccommodationRulesValidatorTest {

    private final AccommodationRulesValidator validator = new AccommodationRulesValidator();

    @Test
    void shouldRejectOverlappingPriceTiers() {
        LocalDate start = LocalDate.now().plusDays(10);

        List<PriceTierRequest> tiers = List.of(
                new PriceTierRequest("Summer", new BigDecimal("1.20"), start, start.plusDays(5)),
                new PriceTierRequest("Holiday", new BigDecimal("1.50"), start.plusDays(5), start.plusDays(8))
        );

        assertThatThrownBy(() -> validator.validatePriceTierRequests(tiers))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("ne smeju da se preklapaju");
    }

    @Test
    void shouldAcceptNonOverlappingPriceTiers() {
        LocalDate start = LocalDate.now().plusDays(10);

        List<PriceTierRequest> tiers = List.of(
                new PriceTierRequest("Summer", new BigDecimal("1.20"), start, start.plusDays(4)),
                new PriceTierRequest("Holiday", new BigDecimal("1.50"), start.plusDays(5), start.plusDays(8))
        );

        assertThatCode(() -> validator.validatePriceTierRequests(tiers))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldRejectInvalidStayRange() {
        LocalDate start = LocalDate.now().plusDays(5);
        LocalDate end = start;

        assertThatThrownBy(() -> validator.validateStayRange(start, end, "Test"))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("krajnji datum mora biti posle početnog");
    }

    @Test
    void shouldRejectOverlappingAvailabilityBlocks() {
        Unit unit = new Unit();
        LocalDate start = LocalDate.now().plusDays(15);
        LocalDate end = start.plusDays(3);

        unit.addAvailabilityBlock(new AvailabilityCalendar(start, end, "Existing", unit));

        assertThatThrownBy(() ->
                validator.validateAvailabilityBlock(unit, start.plusDays(1), end.plusDays(1)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("preklapa");
    }
}