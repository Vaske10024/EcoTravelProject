package com.ecotravel.live;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.TestInstance;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class BaseLiveTest {

    protected static final LiveTestConfig CONFIG = LiveTestConfig.load();

    @BeforeAll
    void enableRestAssuredLoggingOnFailure() {
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    protected RequestSpecification gatewayWithoutAuth() {
        return baseRequest(CONFIG.gatewayBaseUrl());
    }

    protected RequestSpecification gatewayAsAdmin() {
        return authenticatedRequest(CONFIG.gatewayBaseUrl(), CONFIG.adminApiKey());
    }

    protected RequestSpecification gatewayAsGuide() {
        return authenticatedRequest(CONFIG.gatewayBaseUrl(), CONFIG.guideApiKey());
    }

    protected RequestSpecification gatewayAsGuest() {
        return authenticatedRequest(CONFIG.gatewayBaseUrl(), CONFIG.guestApiKey());
    }

    protected RequestSpecification directAuth() {
        return baseRequest(CONFIG.authBaseUrl());
    }

    protected RequestSpecification directAccommodation() {
        return baseRequest(CONFIG.accommodationBaseUrl());
    }

    protected RequestSpecification directBooking() {
        return baseRequest(CONFIG.bookingBaseUrl());
    }

    protected RequestSpecification directFinance() {
        return baseRequest(CONFIG.financeBaseUrl());
    }

    protected RequestSpecification directMaintenance() {
        return baseRequest(CONFIG.maintenanceBaseUrl());
    }

    private RequestSpecification authenticatedRequest(String baseUrl, String apiKey) {
        return baseRequest(baseUrl).header("X-API-KEY", apiKey);
    }

    private RequestSpecification baseRequest(String baseUrl) {
        return RestAssured
                .given()
                .baseUri(baseUrl)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("X-Trace-Id", nextTraceId());
    }

    protected void assertGatewayHeaders(Response response) {
        assertNotBlank(response.getHeader("X-Trace-Id"), "Gateway mora vratiti X-Trace-Id");
        assertNotBlank(response.getHeader("X-Response-Time-Ms"), "Gateway mora vratiti X-Response-Time-Ms");
        assertEquals("OPERATIONAL", response.getHeader("X-Eco-Status"), "Gateway mora vratiti X-Eco-Status=OPERATIONAL");
    }

    protected void assertServiceTraceHeader(Response response) {
        assertNotBlank(response.getHeader("X-Trace-Id"), "Servis mora vratiti X-Trace-Id");
    }

    protected void assertApiError(Response response, int expectedStatus, String expectedMessageFragment) {
        assertEquals(expectedStatus, response.statusCode(), "Neocekivan status");
        assertEquals(expectedStatus, response.jsonPath().getInt("status"));
        assertNotBlank(response.jsonPath().getString("error"), "error polje mora postojati");
        assertNotBlank(response.jsonPath().getString("message"), "message polje mora postojati");
        assertNotBlank(response.jsonPath().getString("traceId"), "traceId polje mora postojati");
        if (expectedMessageFragment != null && !expectedMessageFragment.isBlank()) {
            String actualMessage = response.jsonPath().getString("message");
            assertTrue(
                    actualMessage != null && actualMessage.toLowerCase().contains(expectedMessageFragment.toLowerCase()),
                    "Ocekivani fragment poruke nije nadjen. Actual=" + actualMessage
            );
        }
    }

    protected Long id(Response response) {
        return response.jsonPath().getLong("id");
    }

    protected String uniqueValue(String prefix) {
        return prefix + "-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    protected LocalDate futureDate(int daysAhead) {
        return LocalDate.now().plusDays(daysAhead);
    }

    protected LocalDateTime futureDateTime(int daysAhead, int hour) {
        return LocalDate.now().plusDays(daysAhead).atTime(hour, 0);
    }

    protected void assertMoneyEquals(String expected, Object actual) {
        BigDecimal expectedValue = new BigDecimal(expected).setScale(2, RoundingMode.HALF_UP);
        BigDecimal actualValue = new BigDecimal(String.valueOf(actual)).setScale(2, RoundingMode.HALF_UP);
        assertEquals(0, expectedValue.compareTo(actualValue),
                "Ocekivano=" + expectedValue + ", actual=" + actualValue);
    }

    protected Map<String, Object> facilityPayload(String name, String extraCost) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("name", name);
        payload.put("extraCost", new BigDecimal(extraCost).setScale(2, RoundingMode.HALF_UP));
        return payload;
    }

    protected Map<String, Object> addressPayload(String city, String zipCode, String streetAddress) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("city", city);
        payload.put("zipCode", zipCode);
        payload.put("streetAddress", streetAddress);
        return payload;
    }

    protected Map<String, Object> priceTierPayload(String name, String multiplier, LocalDate startDate, LocalDate endDate) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("name", name);
        payload.put("multiplier", new BigDecimal(multiplier).setScale(2, RoundingMode.HALF_UP));
        payload.put("startDate", startDate.toString());
        payload.put("endDate", endDate.toString());
        return payload;
    }

    protected Map<String, Object> unitPayload(
            String name,
            String unitType,
            String basePricePerNight,
            String city,
            String zipCode,
            String streetAddress,
            List<Map<String, Object>> priceTiers
    ) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("name", name);
        payload.put("unitType", unitType);
        payload.put("basePricePerNight", new BigDecimal(basePricePerNight).setScale(2, RoundingMode.HALF_UP));
        payload.put("address", addressPayload(city, zipCode, streetAddress));
        payload.put("priceTiers", priceTiers == null ? Collections.emptyList() : priceTiers);
        return payload;
    }

    protected Map<String, Object> availabilityBlockPayload(LocalDate startDate, LocalDate endDate, String reason) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("startDate", startDate.toString());
        payload.put("endDate", endDate.toString());
        payload.put("reason", reason);
        return payload;
    }

    protected Map<String, Object> guestPayload(String firstName, String lastName, String email, String phoneNumber) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("firstName", firstName);
        payload.put("lastName", lastName);
        payload.put("email", email);
        payload.put("phoneNumber", phoneNumber);
        return payload;
    }

    protected Map<String, Object> policyPayload(String policyName, int refundPercentage) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("policyName", policyName);
        payload.put("refundPercentage", refundPercentage);
        return payload;
    }

    protected Map<String, Object> addOnPayload(String serviceName, String price) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("serviceName", serviceName);
        payload.put("price", new BigDecimal(price).setScale(2, RoundingMode.HALF_UP));
        return payload;
    }

    protected Map<String, Object> bookingPayload(
            Long unitId,
            Long guestId,
            Long cancellationPolicyId,
            LocalDate startDate,
            LocalDate endDate,
            String pricePerNight,
            List<Map<String, Object>> addOnItems
    ) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("unitId", unitId);
        payload.put("guestId", guestId);
        payload.put("cancellationPolicyId", cancellationPolicyId);
        payload.put("startDate", startDate.toString());
        payload.put("endDate", endDate.toString());
        payload.put("pricePerNight", new BigDecimal(pricePerNight).setScale(2, RoundingMode.HALF_UP));
        payload.put("addOnItems", addOnItems == null ? Collections.emptyList() : addOnItems);
        return payload;
    }

    protected Map<String, Object> bookingStatusPayload(String status) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("status", status);
        return payload;
    }

    protected Map<String, Object> invoicePayload(Long bookingId, Long taxRateId, String subtotal, LocalDate dueDate) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("bookingId", bookingId);
        payload.put("taxRateId", taxRateId);
        payload.put("subtotal", new BigDecimal(subtotal).setScale(2, RoundingMode.HALF_UP));
        payload.put("dueDate", dueDate.toString());
        return payload;
    }

    protected Map<String, Object> transactionPayload(Long paymentMethodId, String amount, String externalTransactionId) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("paymentMethodId", paymentMethodId);
        payload.put("amount", new BigDecimal(amount).setScale(2, RoundingMode.HALF_UP));
        payload.put("externalTransactionId", externalTransactionId);
        return payload;
    }

    protected Map<String, Object> workerPayload(String firstName, String lastName, String speciality) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("firstName", firstName);
        payload.put("lastName", lastName);
        payload.put("speciality", speciality);
        return payload;
    }

    protected Map<String, Object> taskPayload(String taskName, int estimatedDurationHours) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("taskName", taskName);
        payload.put("estimatedDurationHours", estimatedDurationHours);
        return payload;
    }

    protected Map<String, Object> workOrderPayload(
            Long unitId,
            Long workerId,
            Long taskId,
            LocalDateTime scheduledFor,
            String notes
    ) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("unitId", unitId);
        payload.put("workerId", workerId);
        payload.put("taskId", taskId);
        payload.put("scheduledFor", scheduledFor.toString());
        payload.put("notes", notes);
        return payload;
    }

    protected String nextTraceId() {
        return UUID.randomUUID().toString();
    }

    protected void assertNotBlank(String value, String message) {
        assertNotNull(value, message);
        assertFalse(value.isBlank(), message);
    }
}