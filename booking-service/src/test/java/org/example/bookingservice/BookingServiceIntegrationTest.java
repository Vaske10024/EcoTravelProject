package org.example.bookingservice;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.example.bookingservice.Client.AccommodationClient;
import org.example.bookingservice.dto.response.RemoteAvailabilityResponse;
import org.example.bookingservice.dto.response.RemotePricePreviewResponse;
import org.example.bookingservice.dto.response.RemoteUnitSummaryResponse;
import org.example.bookingservice.enums.BookingStatus;
import org.example.bookingservice.exception.RemoteServerException;
import org.example.bookingservice.repository.BookingRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class BookingServiceIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired BookingRepository bookingRepository;

    @MockBean AccommodationClient accommodationClient;

    @BeforeEach
    void resetMocks() {
        org.mockito.Mockito.reset(accommodationClient);
    }

    @Test
    void shouldCreateUpdateChangeStatusAndDeleteBooking() throws Exception {
        LocalDate start = LocalDate.now().plusDays(10);
        LocalDate end = start.plusDays(4);
        stubAccommodationHappy(1L, start, end, new BigDecimal("400.00"));

        MvcResult createResult = mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(bookingPayload(1L, 1L, 1L, start, end,
                                new BigDecimal("95.00"),
                                List.of(
                                        addOn("Breakfast", new BigDecimal("15.50")),
                                        addOn("Parking", new BigDecimal("5.00"))
                                )))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.numberOfNights").value(4))
                .andExpect(jsonPath("$.totalPrice").value(420.50))
                .andExpect(jsonPath("$.statusLogs.length()").value(1))
                .andExpect(jsonPath("$.statusLogs[0].newStatus").value("PENDING"))
                .andReturn();

        Long bookingId = readId(createResult);

        LocalDate updatedStart = start.plusDays(1);
        LocalDate updatedEnd = updatedStart.plusDays(3);
        stubAccommodationHappy(1L, updatedStart, updatedEnd, new BigDecimal("450.00"));

        mockMvc.perform(put("/api/bookings/{id}", bookingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(bookingPayload(1L, 2L, 2L, updatedStart, updatedEnd,
                                new BigDecimal("120.00"),
                                List.of(addOn("Dinner", new BigDecimal("30.00")))
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.guest.id").value(2))
                .andExpect(jsonPath("$.cancellationPolicy.id").value(2))
                .andExpect(jsonPath("$.totalPrice").value(480.00))
                .andExpect(jsonPath("$.addOnItems.length()").value(1))
                .andExpect(jsonPath("$.addOnItems[0].serviceName").value("Dinner"));

        mockMvc.perform(patch("/api/bookings/{id}/status", bookingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("status", "CONFIRMED"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.statusLogs[0].newStatus").value("CONFIRMED"));

        mockMvc.perform(delete("/api/bookings/{id}", bookingId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("PENDING ili CANCELLED")));

        mockMvc.perform(patch("/api/bookings/{id}/status", bookingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("status", "CANCELLED"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        mockMvc.perform(delete("/api/bookings/{id}", bookingId))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldRejectOverlappingBookingForSameUnit() throws Exception {
        LocalDate start = LocalDate.now().plusDays(20);
        LocalDate end = start.plusDays(3);

        stubAccommodationHappy(1L, start, end, new BigDecimal("300.00"));

        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(bookingPayload(1L, 1L, 1L, start, end,
                                new BigDecimal("100.00"), List.of()))))
                .andExpect(status().isCreated());

        stubAccommodationHappy(1L, start.plusDays(1), end.plusDays(1), new BigDecimal("300.00"));

        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(bookingPayload(1L, 2L, 1L, start.plusDays(1), end.plusDays(1),
                                new BigDecimal("100.00"), List.of()))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("već rezervisan")));
    }

    @Test
    void shouldRejectInvalidBookingPayload() throws Exception {
        LocalDate start = LocalDate.now().plusDays(10);

        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "unitId", 1,
                                "guestId", 1,
                                "cancellationPolicyId", 1,
                                "startDate", start.toString(),
                                "endDate", start.toString(),
                                "pricePerNight", new BigDecimal("0.00"),
                                "addOnItems", List.of(Map.of(
                                        "serviceName", "",
                                        "price", new BigDecimal("-1.00")
                                ))
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validacija nije prosla."))
                .andExpect(jsonPath("$.validationErrors.pricePerNight").exists());
    }

    @Test
    void shouldRejectInvalidStatusTransition() throws Exception {
        LocalDate start = LocalDate.now().plusDays(15);
        LocalDate end = start.plusDays(2);
        stubAccommodationHappy(1L, start, end, new BigDecimal("220.00"));

        Long bookingId = readId(mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(bookingPayload(1L, 1L, 1L, start, end,
                                new BigDecimal("90.00"), List.of()))))
                .andExpect(status().isCreated())
                .andReturn());

        mockMvc.perform(patch("/api/bookings/{id}/status", bookingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("status", "COMPLETED"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("Dozvoljeni prelazi iz PENDING")));
    }

    @Test
    void shouldReturnInternalBookingEndpoints() throws Exception {
        LocalDate start = LocalDate.now().plusDays(25);
        LocalDate end = start.plusDays(2);
        stubAccommodationHappy(2L, start, end, new BigDecimal("180.00"));

        Long bookingId = readId(mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(bookingPayload(2L, 1L, 1L, start, end,
                                new BigDecimal("90.00"), List.of()))))
                .andExpect(status().isCreated())
                .andReturn());

        mockMvc.perform(get("/api/internal/bookings/{id}/summary", bookingId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bookingId").value(bookingId))
                .andExpect(jsonPath("$.guestFullName").value("Marko Markovic"))
                .andExpect(jsonPath("$.serviceAvailable").value(true));

        mockMvc.perform(get("/api/internal/bookings/{id}/financial-details", bookingId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bookingId").value(bookingId))
                .andExpect(jsonPath("$.unitId").value(2))
                .andExpect(jsonPath("$.totalPrice").value(180.00));

        mockMvc.perform(get("/api/internal/bookings/{id}/exists", bookingId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exists").value(true));
    }

    @Test
    void shouldCreateUpdateAndDeleteGuest() throws Exception {
        MvcResult createResult = mockMvc.perform(post("/api/guests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "firstName", "  Ana  ",
                                "lastName", "  Anić ",
                                "email", " ANA@MAIL.COM ",
                                "phoneNumber", "+381641234567"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("ana@mail.com"))
                .andReturn();

        Long guestId = readId(createResult);

        mockMvc.perform(get("/api/guests/{id}", guestId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Ana"));

        mockMvc.perform(put("/api/guests/{id}", guestId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "firstName", "Ana Updated",
                                "lastName", "Anić Updated",
                                "email", "ana.updated@mail.com",
                                "phoneNumber", "+381640000000"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ana.updated@mail.com"));

        mockMvc.perform(get("/api/guests"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].email", hasItem("ana.updated@mail.com")));

        mockMvc.perform(delete("/api/guests/{id}", guestId))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldRejectDuplicateGuestEmail() throws Exception {
        mockMvc.perform(post("/api/guests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "firstName", "Mika",
                                "lastName", "Mikić",
                                "email", "MARKO@GMAIL.COM",
                                "phoneNumber", "+381641234567"
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("email-om već postoji")));
    }

    @Test
    void shouldRejectDeletingGuestUsedByBooking() throws Exception {
        LocalDate start = LocalDate.now().plusDays(12);
        LocalDate end = start.plusDays(2);
        stubAccommodationHappy(3L, start, end, new BigDecimal("200.00"));

        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(bookingPayload(3L, 1L, 1L, start, end,
                                new BigDecimal("100.00"), List.of()))))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/guests/{id}", 1L))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("ima povezane rezervacije")));
    }

    @Test
    void shouldCreateUpdateAndDeleteCancellationPolicy() throws Exception {
        MvcResult createResult = mockMvc.perform(post("/api/cancellation-policies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "policyName", " Fleksibilna politika ",
                                "refundPercentage", 70
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.policyName").value("Fleksibilna politika"))
                .andReturn();

        Long policyId = readId(createResult);

        mockMvc.perform(get("/api/cancellation-policies/{id}", policyId))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/cancellation-policies/{id}", policyId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "policyName", "Stroga politika",
                                "refundPercentage", 20
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.refundPercentage").value(20));

        mockMvc.perform(get("/api/cancellation-policies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].policyName", hasItem("Stroga politika")));

        mockMvc.perform(delete("/api/cancellation-policies/{id}", policyId))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldRejectDeletingUsedCancellationPolicy() throws Exception {
        LocalDate start = LocalDate.now().plusDays(18);
        LocalDate end = start.plusDays(2);
        stubAccommodationHappy(4L, start, end, new BigDecimal("210.00"));

        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(bookingPayload(4L, 1L, 1L, start, end,
                                new BigDecimal("105.00"), List.of()))))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/cancellation-policies/{id}", 1L))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("koriste rezervacije")));
    }

    @Test
    void shouldGetBookingsByFilters() throws Exception {
        LocalDate start1 = LocalDate.now().plusDays(30);
        LocalDate end1 = start1.plusDays(2);
        LocalDate start2 = LocalDate.now().plusDays(40);
        LocalDate end2 = start2.plusDays(2);

        stubAccommodationHappy(10L, start1, end1, new BigDecimal("200.00"));
        stubAccommodationHappy(20L, start2, end2, new BigDecimal("300.00"));

        Long firstId = readId(mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(bookingPayload(10L, 1L, 1L, start1, end1,
                                new BigDecimal("100.00"), List.of()))))
                .andExpect(status().isCreated())
                .andReturn());

        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(bookingPayload(20L, 2L, 2L, start2, end2,
                                new BigDecimal("150.00"), List.of()))))
                .andExpect(status().isCreated());

        mockMvc.perform(patch("/api/bookings/{id}/status", firstId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("status", "CONFIRMED"))))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/bookings")
                        .param("guestId", "1")
                        .param("unitId", "10")
                        .param("status", BookingStatus.CONFIRMED.name()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].unitId").value(10))
                .andExpect(jsonPath("$[0].status").value("CONFIRMED"));
    }

    @Test
    void shouldReturn503WhenAccommodationServiceFallsBack() throws Exception {
        given(accommodationClient.getUnitSummary(anyLong()))
                .willThrow(new RemoteServerException(HttpStatus.SERVICE_UNAVAILABLE, "down"));

        LocalDate start = LocalDate.now().plusDays(10);
        LocalDate end = start.plusDays(2);

        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(bookingPayload(99L, 1L, 1L, start, end,
                                new BigDecimal("90.00"), List.of()))))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value("Accommodation servis je trenutno nedostupan."));
    }

    private void stubAccommodationHappy(Long unitId, LocalDate start, LocalDate end, BigDecimal total) {
        given(accommodationClient.getUnitSummary(unitId))
                .willReturn(new RemoteUnitSummaryResponse(
                        unitId, "Remote Unit", "Test City", "CABIN", new BigDecimal("100.00"),
                        true, false, "LIVE", "ok"
                ));
        given(accommodationClient.checkAvailability(unitId, start, end))
                .willReturn(new RemoteAvailabilityResponse(
                        unitId, start, end, true, false, "LIVE", "available"
                ));
        given(accommodationClient.getPricePreview(unitId, start, end))
                .willReturn(new RemotePricePreviewResponse(
                        unitId, start, end,
                        (long) java.time.temporal.ChronoUnit.DAYS.between(start, end),
                        new BigDecimal("100.00"),
                        total,
                        false, "LIVE", "preview"
                ));
    }

    private Map<String, Object> bookingPayload(Long unitId,
                                               Long guestId,
                                               Long policyId,
                                               LocalDate start,
                                               LocalDate end,
                                               BigDecimal pricePerNight,
                                               List<Map<String, Object>> addOns) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("unitId", unitId);
        payload.put("guestId", guestId);
        payload.put("cancellationPolicyId", policyId);
        payload.put("startDate", start.toString());
        payload.put("endDate", end.toString());
        payload.put("pricePerNight", pricePerNight);
        payload.put("addOnItems", addOns);
        return payload;
    }

    private Map<String, Object> addOn(String name, BigDecimal price) {
        return Map.of("serviceName", name, "price", price);
    }

    private String json(Object value) throws Exception {
        return objectMapper.writeValueAsString(value);
    }

    private Long readId(MvcResult result) throws Exception {
        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        return root.get("id").asLong();
    }
}