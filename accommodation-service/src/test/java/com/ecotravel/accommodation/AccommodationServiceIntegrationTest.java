package com.ecotravel.accommodation;

import com.ecotravel.accommodation.repository.FacilityRepository;
import com.ecotravel.accommodation.repository.UnitRepository;
import com.ecotravel.accommodation.service.FailureSimulationService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AccommodationServiceIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired FacilityRepository facilityRepository;
    @Autowired UnitRepository unitRepository;
    @Autowired FailureSimulationService failureSimulationService;

    @AfterEach
    void resetFailureMode() {
        failureSimulationService.setFailureMode(false);
    }

    @Test
    void shouldCreateFacilityAndListFacilities() throws Exception {
        int before = facilityRepository.findAll().size();

        mockMvc.perform(post("/api/facilities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "name", "Sauna",
                                "extraCost", new BigDecimal("18.50")
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Sauna"))
                .andExpect(jsonPath("$.extraCost").value(18.50));

        assertThat(facilityRepository.findAll()).hasSize(before + 1);

        mockMvc.perform(get("/api/facilities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name", hasItem("Sauna")));
    }

    @Test
    void shouldRejectDuplicateFacility() throws Exception {
        mockMvc.perform(post("/api/facilities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "name", "Parking",
                                "extraCost", new BigDecimal("5.00")
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("već postoji")));
    }

    @Test
    void shouldCreateReadUpdateAndDeleteUnit() throws Exception {
        LocalDate tierStart = LocalDate.now().plusDays(30);
        LocalDate tierEnd = tierStart.plusDays(4);

        MvcResult createResult = mockMvc.perform(post("/api/units")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(unitPayload(
                                "Eco House Test",
                                "ECO_HOUSE",
                                new BigDecimal("120.00"),
                                "Novi Sad",
                                List.of(Map.of(
                                        "name", "Peak",
                                        "multiplier", new BigDecimal("1.30"),
                                        "startDate", tierStart.toString(),
                                        "endDate", tierEnd.toString()
                                ))
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Eco House Test"))
                .andExpect(jsonPath("$.address.city").value("Novi Sad"))
                .andReturn();

        Long unitId = readId(createResult);

        mockMvc.perform(get("/api/units/{id}", unitId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(unitId))
                .andExpect(jsonPath("$.priceTiers.length()").value(1));

        mockMvc.perform(put("/api/units/{id}", unitId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(unitPayload(
                                "Eco House Test Deluxe",
                                "CABIN",
                                new BigDecimal("150.00"),
                                "Subotica",
                                List.of(Map.of(
                                        "name", "Holiday",
                                        "multiplier", new BigDecimal("1.50"),
                                        "startDate", tierStart.plusDays(10).toString(),
                                        "endDate", tierEnd.plusDays(10).toString()
                                ))
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Eco House Test Deluxe"))
                .andExpect(jsonPath("$.unitType").value("CABIN"))
                .andExpect(jsonPath("$.basePricePerNight").value(150.00))
                .andExpect(jsonPath("$.address.city").value("Subotica"))
                .andExpect(jsonPath("$.priceTiers[0].name").value("Holiday"));

        mockMvc.perform(delete("/api/units/{id}", unitId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/units/{id}", unitId))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectInvalidUnitPayload() throws Exception {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("name", "");
        payload.put("unitType", "CABIN");
        payload.put("basePricePerNight", new BigDecimal("0.50"));
        payload.put("address", Map.of(
                "city", "",
                "zipCode", "12345",
                "streetAddress", "Street 1"
        ));
        payload.put("priceTiers", List.of());

        mockMvc.perform(post("/api/units")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(payload)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validacija nije prosla."))
                .andExpect(jsonPath("$.validationErrors.name").exists())
                .andExpect(jsonPath("$.validationErrors['address.city']").exists());
    }

    @Test
    void shouldSearchUnitsByFiltersAndAvailability() throws Exception {
        MvcResult createResult = mockMvc.perform(post("/api/units")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(unitPayload(
                                "Searchable Cabin",
                                "CABIN",
                                new BigDecimal("90.00"),
                                "Kragujevac",
                                List.of()
                        ))))
                .andExpect(status().isCreated())
                .andReturn();

        Long unitId = readId(createResult);
        LocalDate blockedFrom = LocalDate.now().plusDays(20);
        LocalDate blockedTo = blockedFrom.plusDays(3);

        mockMvc.perform(post("/api/units/{id}/availability-blocks", unitId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "startDate", blockedFrom.toString(),
                                "endDate", blockedTo.toString(),
                                "reason", "Maintenance"
                        ))))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/units/search")
                        .param("city", "Kragujevac")
                        .param("type", "CABIN")
                        .param("maxPrice", "100")
                        .param("availableFrom", blockedFrom.toString())
                        .param("availableTo", blockedFrom.plusDays(1).toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name", not(hasItem("Searchable Cabin"))));

        mockMvc.perform(get("/api/units/search")
                        .param("city", "Kragujevac")
                        .param("type", "CABIN")
                        .param("maxPrice", "100")
                        .param("availableFrom", blockedTo.plusDays(1).toString())
                        .param("availableTo", blockedTo.plusDays(2).toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name", hasItem("Searchable Cabin")));
    }

    @Test
    void shouldAddFacilityAndRejectDuplicateAddition() throws Exception {
        Long facilityId = createFacility("Hot tub", new BigDecimal("25.00"));
        Long unitId = createUnit("Facility Cabin", "CABIN", new BigDecimal("100.00"), "Niš", List.of());

        mockMvc.perform(post("/api/units/{id}/facilities/{facilityId}", unitId, facilityId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.facilities[*].name", hasItem("Hot tub")));

        mockMvc.perform(post("/api/units/{id}/facilities/{facilityId}", unitId, facilityId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("već dodat")));
    }

    @Test
    void shouldAddAvailabilityBlockAndRejectOverlap() throws Exception {
        Long unitId = createUnit("Blocked Cabin", "CABIN", new BigDecimal("110.00"), "Čačak", List.of());
        LocalDate start = LocalDate.now().plusDays(40);
        LocalDate end = start.plusDays(2);

        mockMvc.perform(post("/api/units/{id}/availability-blocks", unitId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "startDate", start.toString(),
                                "endDate", end.toString(),
                                "reason", "Renovation"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reason").value("Renovation"));

        mockMvc.perform(post("/api/units/{id}/availability-blocks", unitId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "startDate", start.plusDays(1).toString(),
                                "endDate", end.plusDays(1).toString(),
                                "reason", "Overlap"
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("preklapa")));
    }

    @Test
    void shouldEstimatePriceAndExposeInternalLiveEndpoints() throws Exception {
        LocalDate start = LocalDate.now().plusDays(50);
        LocalDate end = start.plusDays(2);

        Long facilityId = createFacility("Fireplace", new BigDecimal("10.00"));
        Long unitId = createUnit(
                "Preview Cabin",
                "CABIN",
                new BigDecimal("100.00"),
                "Kopaonik",
                List.of(Map.of(
                        "name", "Winter",
                        "multiplier", new BigDecimal("1.50"),
                        "startDate", start.minusDays(1).toString(),
                        "endDate", end.plusDays(1).toString()
                ))
        );

        mockMvc.perform(post("/api/units/{id}/facilities/{facilityId}", unitId, facilityId))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/units/{id}/price-estimate", unitId)
                        .param("startDate", start.toString())
                        .param("endDate", end.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unitId").value(unitId))
                .andExpect(jsonPath("$.nights").value(2))
                .andExpect(jsonPath("$.nightlyBaseWithFacilities").value(110.00))
                .andExpect(jsonPath("$.totalPrice").value(330.00));

        mockMvc.perform(get("/api/internal/units/{id}/summary", unitId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exists").value(true))
                .andExpect(jsonPath("$.fallback").value(false))
                .andExpect(jsonPath("$.source").value("LIVE"));

        mockMvc.perform(get("/api/internal/units/{id}/availability", unitId)
                        .param("startDate", start.toString())
                        .param("endDate", end.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(true))
                .andExpect(jsonPath("$.fallback").value(false));

        mockMvc.perform(get("/api/internal/units/{id}/price-preview", unitId)
                        .param("startDate", start.toString())
                        .param("endDate", end.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nightlyBase").value(110.00))
                .andExpect(jsonPath("$.total").value(330.00))
                .andExpect(jsonPath("$.fallback").value(false));
    }

    @Test
    void shouldRejectPriceEstimateWhenUnitIsBlocked() throws Exception {
        Long unitId = createUnit("Busy Cabin", "CABIN", new BigDecimal("100.00"), "Bor", List.of());
        LocalDate start = LocalDate.now().plusDays(60);
        LocalDate end = start.plusDays(2);

        mockMvc.perform(post("/api/units/{id}/availability-blocks", unitId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "startDate", start.toString(),
                                "endDate", end.toString(),
                                "reason", "Blocked"
                        ))))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/units/{id}/price-estimate", unitId)
                        .param("startDate", start.toString())
                        .param("endDate", end.toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("nije dostupna")));
    }

    @Test
    void shouldToggleFailureModeAndReturn503ForInternalRead() throws Exception {
        Long unitId = createUnit("Failure Cabin", "CABIN", new BigDecimal("80.00"), "Sombor", List.of());

        mockMvc.perform(post("/api/internal/simulation/failure/true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.failureModeEnabled").value(true));

        mockMvc.perform(get("/api/internal/units/{id}/summary", unitId)
                        .header("X-Trace-Id", "trace-accommodation-1"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(header().string("X-Trace-Id", "trace-accommodation-1"))
                .andExpect(jsonPath("$.message").value(containsString("Simulirani kvar")));
    }

    private Long createFacility(String name, BigDecimal extraCost) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/facilities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "name", name,
                                "extraCost", extraCost
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        return readId(result);
    }

    private Long createUnit(String name,
                            String type,
                            BigDecimal basePrice,
                            String city,
                            List<Map<String, Object>> tiers) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/units")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(unitPayload(name, type, basePrice, city, tiers))))
                .andExpect(status().isCreated())
                .andReturn();
        return readId(result);
    }

    private Map<String, Object> unitPayload(String name,
                                            String type,
                                            BigDecimal basePrice,
                                            String city,
                                            List<Map<String, Object>> tiers) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("name", name);
        payload.put("unitType", type);
        payload.put("basePricePerNight", basePrice);
        payload.put("address", Map.of(
                "city", city,
                "zipCode", "11000",
                "streetAddress", "Test Street 1"
        ));
        payload.put("priceTiers", tiers);
        return payload;
    }

    private Long readId(MvcResult result) throws Exception {
        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        return root.get("id").asLong();
    }

    private String json(Object value) throws Exception {
        return objectMapper.writeValueAsString(value);
    }
}