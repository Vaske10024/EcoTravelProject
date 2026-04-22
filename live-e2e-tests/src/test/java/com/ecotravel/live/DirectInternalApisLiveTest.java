package com.ecotravel.live;

import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DirectInternalApisLiveTest extends BaseLiveTest {

    @Test
    void auth_internal_validate_and_user_lookup_work_with_seed_admin_user() {
        Response validate = directAuth()
                .header("X-API-KEY", CONFIG.adminApiKey())
                .when()
                .get("/api/internal/auth/validate");

        assertEquals(200, validate.statusCode());
        assertServiceTraceHeader(validate);
        assertTrue(validate.jsonPath().getBoolean("authenticated"));
        assertEquals("admin", validate.jsonPath().getString("username"));
        List<String> roles = validate.jsonPath().getList("roles", String.class);
        assertTrue(roles.contains("ADMIN"));

        Response lookup = directAuth()
                .when()
                .get("/api/internal/auth/users/{username}", "admin");

        assertEquals(200, lookup.statusCode());
        assertServiceTraceHeader(lookup);
        assertEquals("admin", lookup.jsonPath().getString("username"));
        assertTrue(lookup.jsonPath().getBoolean("enabled"));
        assertTrue(lookup.jsonPath().getList("roles", String.class).contains("ADMIN"));
    }

    @Test
    void auth_internal_validate_returns_401_for_invalid_key() {
        Response response = directAuth()
                .header("X-API-KEY", "NOT-A-VALID-KEY")
                .when()
                .get("/api/internal/auth/validate");

        assertServiceTraceHeader(response);
        assertApiError(response, 401, "API");
    }

    @Test
    void accommodation_internal_endpoints_return_live_seed_data() {
        Response summary = directAccommodation()
                .when()
                .get("/api/internal/units/{id}/summary", 1);

        assertEquals(200, summary.statusCode());
        assertServiceTraceHeader(summary);
        assertTrue(summary.jsonPath().getBoolean("exists"));
        assertFalse(summary.jsonPath().getBoolean("fallback"));
        assertEquals("LIVE", summary.jsonPath().getString("source"));

        Response availability = directAccommodation()
                .queryParam("startDate", "2026-08-10")
                .queryParam("endDate", "2026-08-12")
                .when()
                .get("/api/internal/units/{id}/availability", 1);

        assertEquals(200, availability.statusCode());
        assertServiceTraceHeader(availability);
        assertFalse(availability.jsonPath().getBoolean("available"));
        assertFalse(availability.jsonPath().getBoolean("fallback"));
        assertEquals("LIVE", availability.jsonPath().getString("source"));

        Response pricePreview = directAccommodation()
                .queryParam("startDate", "2026-07-10")
                .queryParam("endDate", "2026-07-13")
                .when()
                .get("/api/internal/units/{id}/price-preview", 1);

        assertEquals(200, pricePreview.statusCode());
        assertServiceTraceHeader(pricePreview);
        assertEquals(3, pricePreview.jsonPath().getInt("nights"));
        assertMoneyEquals("110.00", pricePreview.jsonPath().getString("nightlyBase"));
        assertMoneyEquals("495.00", pricePreview.jsonPath().getString("total"));
        assertFalse(pricePreview.jsonPath().getBoolean("fallback"));
        assertEquals("LIVE", pricePreview.jsonPath().getString("source"));
    }

    @Test
    void booking_internal_endpoints_work_for_real_live_booking_created_directly_on_service() {
        Long unitId = null;
        Long bookingId = null;

        try {
            Response unitCreate = directAccommodation()
                    .body(unitPayload(
                            uniqueValue("Direct Booking Unit"),
                            "TENT",
                            "70.00",
                            uniqueValue("DirectCity"),
                            "21000",
                            "Direct Internal Street 1",
                            Collections.emptyList()
                    ))
                    .when()
                    .post("/api/units");

            assertEquals(201, unitCreate.statusCode());
            assertServiceTraceHeader(unitCreate);
            unitId = id(unitCreate);

            LocalDate startDate = futureDate(40);
            LocalDate endDate = startDate.plusDays(2);

            Response createBooking = directBooking()
                    .body(bookingPayload(
                            unitId,
                            1L,
                            1L,
                            startDate,
                            endDate,
                            "70.00",
                            Collections.emptyList()
                    ))
                    .when()
                    .post("/api/bookings");

            assertEquals(201, createBooking.statusCode());
            assertServiceTraceHeader(createBooking);
            bookingId = id(createBooking);

            Response summary = directBooking()
                    .when()
                    .get("/api/internal/bookings/{id}/summary", bookingId);

            assertEquals(200, summary.statusCode());
            assertServiceTraceHeader(summary);
            assertTrue(summary.jsonPath().getBoolean("serviceAvailable"));
            assertEquals(bookingId, summary.jsonPath().getLong("bookingId"));
            assertEquals(unitId, summary.jsonPath().getLong("unitId"));

            Response financialDetails = directBooking()
                    .when()
                    .get("/api/internal/bookings/{id}/financial-details", bookingId);

            assertEquals(200, financialDetails.statusCode());
            assertServiceTraceHeader(financialDetails);
            assertTrue(financialDetails.jsonPath().getBoolean("serviceAvailable"));
            assertEquals(bookingId, financialDetails.jsonPath().getLong("bookingId"));
            assertEquals(unitId, financialDetails.jsonPath().getLong("unitId"));

            Response exists = directBooking()
                    .when()
                    .get("/api/internal/bookings/{id}/exists", bookingId);

            assertEquals(200, exists.statusCode());
            assertServiceTraceHeader(exists);
            assertTrue(exists.jsonPath().getBoolean("exists"));
            assertTrue(exists.jsonPath().getBoolean("serviceAvailable"));
        } finally {
            if (bookingId != null) {
                directBooking()
                        .when()
                        .delete("/api/bookings/{id}", bookingId);
            }
            if (unitId != null) {
                directAccommodation()
                        .when()
                        .delete("/api/units/{id}", unitId);
            }
        }
    }
}