package com.ecotravel.live;

import io.restassured.response.Response;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GatewayRateLimitLiveTest extends BaseLiveTest {

    @Test
    void post_bookings_is_rate_limited_after_five_requests_per_minute_for_same_api_key() {
        Assumptions.assumeTrue(
                CONFIG.enableRateLimitTests(),
                "Set -Dlive.test.enable.rate-limit=true to enable this test."
        );

        Long unitId = null;
        List<Long> createdBookingIds = new ArrayList<>();

        try {
            Response createUnit = gatewayAsAdmin()
                    .body(unitPayload(
                            uniqueValue("Rate Limit Unit"),
                            "TENT",
                            "80.00",
                            uniqueValue("RateLimitCity"),
                            "18000",
                            "Rate Limit Street 1",
                            Collections.emptyList()
                    ))
                    .when()
                    .post("/api/units");

            assertEquals(201, createUnit.statusCode());
            assertGatewayHeaders(createUnit);
            unitId = id(createUnit);

            for (int i = 0; i < 5; i++) {
                LocalDate start = futureDate(60 + (i * 3));
                LocalDate end = start.plusDays(2);

                Response bookingCreate = gatewayAsGuest()
                        .body(bookingPayload(
                                unitId,
                                1L,
                                1L,
                                start,
                                end,
                                "80.00",
                                Collections.emptyList()
                        ))
                        .when()
                        .post("/api/bookings");

                assertEquals(201, bookingCreate.statusCode(), "Prvih 5 zahteva mora proci");
                assertGatewayHeaders(bookingCreate);
                createdBookingIds.add(id(bookingCreate));
            }

            LocalDate limitedStart = futureDate(90);
            LocalDate limitedEnd = limitedStart.plusDays(2);

            Response rateLimited = gatewayAsGuest()
                    .body(bookingPayload(
                            unitId,
                            1L,
                            1L,
                            limitedStart,
                            limitedEnd,
                            "80.00",
                            Collections.emptyList()
                    ))
                    .when()
                    .post("/api/bookings");

            assertGatewayHeaders(rateLimited);
            assertApiError(rateLimited, 429, "Prekoracen");
            assertNotBlank(rateLimited.getHeader("Retry-After"), "Retry-After mora biti postavljen");
        } finally {
            for (Long bookingId : createdBookingIds) {
                gatewayAsAdmin()
                        .when()
                        .delete("/api/bookings/{id}", bookingId);
            }
            if (unitId != null) {
                gatewayAsAdmin()
                        .when()
                        .delete("/api/units/{id}", unitId);
            }
        }
    }
}