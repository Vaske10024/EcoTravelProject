package com.ecotravel.live;

import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GatewaySecuritySmokeLiveTest extends BaseLiveTest {

    @Test
    void gateway_health_is_public() {
        Response response = gatewayWithoutAuth()
                .when()
                .get("/actuator/health");

        assertEquals(200, response.statusCode());
        assertEquals("UP", response.jsonPath().getString("status"));
    }

    @Test
    void secured_route_without_api_key_returns_401() {
        Response response = gatewayWithoutAuth()
                .when()
                .get("/api/facilities");

        assertGatewayHeaders(response);
        assertApiError(response, 401, "X-API-KEY");
    }

    @Test
    void secured_route_with_invalid_api_key_returns_401() {
        Response response = gatewayWithoutAuth()
                .header("X-API-KEY", "INVALID-KEY-999")
                .when()
                .get("/api/facilities");

        assertGatewayHeaders(response);
        assertApiError(response, 401, "API");
    }

    @Test
    void guest_can_read_facilities_but_cannot_create_facility() {
        Response getFacilities = gatewayAsGuest()
                .when()
                .get("/api/facilities");

        assertEquals(200, getFacilities.statusCode());
        assertGatewayHeaders(getFacilities);
        List<String> facilityNames = getFacilities.jsonPath().getList("name", String.class);
        assertNotNull(facilityNames);
        assertFalse(facilityNames.isEmpty());

        Response createFacility = gatewayAsGuest()
                .body(facilityPayload(uniqueValue("guest-denied-facility"), "9.99"))
                .when()
                .post("/api/facilities");

        assertGatewayHeaders(createFacility);
        assertApiError(createFacility, 403, "pristupa");
    }

    @Test
    void guest_cannot_read_tax_rates_but_guide_can() {
        Response guestResponse = gatewayAsGuest()
                .when()
                .get("/api/tax-rates");

        assertGatewayHeaders(guestResponse);
        assertApiError(guestResponse, 403, "pristupa");

        Response guideResponse = gatewayAsGuide()
                .when()
                .get("/api/tax-rates");

        assertEquals(200, guideResponse.statusCode());
        assertGatewayHeaders(guideResponse);
        assertFalse(guideResponse.jsonPath().getList("id", Integer.class).isEmpty());
    }

    @Test
    void admin_can_create_facility_and_read_it_back() {
        String facilityName = uniqueValue("live-smoke-facility");

        Response createResponse = gatewayAsAdmin()
                .body(facilityPayload(facilityName, "17.50"))
                .when()
                .post("/api/facilities");

        assertEquals(201, createResponse.statusCode());
        assertGatewayHeaders(createResponse);
        assertEquals(facilityName, createResponse.jsonPath().getString("name"));
        assertMoneyEquals("17.50", createResponse.jsonPath().getString("extraCost"));

        Response listResponse = gatewayAsAdmin()
                .when()
                .get("/api/facilities");

        assertEquals(200, listResponse.statusCode());
        assertGatewayHeaders(listResponse);
        List<String> facilityNames = listResponse.jsonPath().getList("name", String.class);
        assertTrue(facilityNames.contains(facilityName));
    }
}