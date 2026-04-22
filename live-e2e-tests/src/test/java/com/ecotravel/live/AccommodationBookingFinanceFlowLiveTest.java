package com.ecotravel.live;

import io.restassured.response.Response;
import org.junit.jupiter.api.*;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class AccommodationBookingFinanceFlowLiveTest extends BaseLiveTest {

    private Long facilityId;
    private Long unitId;
    private Long guestId;
    private Long policyId;
    private Long bookingId;
    private Long invoiceId;

    private LocalDate bookingStart;
    private LocalDate bookingEnd;
    private LocalDate blockedStart;
    private LocalDate blockedEnd;

    private String cityName;
    private String firstPaymentExternalId;

    @BeforeAll
    void initScenarioData() {
        bookingStart = futureDate(20);
        bookingEnd = bookingStart.plusDays(3);
        blockedStart = bookingEnd.plusDays(4);
        blockedEnd = blockedStart.plusDays(2);
        cityName = uniqueValue("LiveCity");
    }

    @Test
    @Order(1)
    void admin_can_create_unit_with_price_tier_and_attach_facility() {
        String facilityName = uniqueValue("live-flow-facility");

        Response facilityCreate = gatewayAsAdmin()
                .body(facilityPayload(facilityName, "15.00"))
                .when()
                .post("/api/facilities");

        assertEquals(201, facilityCreate.statusCode());
        assertGatewayHeaders(facilityCreate);
        facilityId = id(facilityCreate);

        Response unitCreate = gatewayAsAdmin()
                .body(unitPayload(
                        uniqueValue("Live Cabin"),
                        "CABIN",
                        "100.00",
                        cityName,
                        "11000",
                        "Integration Street 10",
                        List.of(priceTierPayload("Peak", "1.20", bookingStart, bookingEnd.minusDays(1)))
                ))
                .when()
                .post("/api/units");

        assertEquals(201, unitCreate.statusCode());
        assertGatewayHeaders(unitCreate);
        unitId = id(unitCreate);

        Response addFacility = gatewayAsAdmin()
                .when()
                .post("/api/units/{unitId}/facilities/{facilityId}", unitId, facilityId);

        assertEquals(200, addFacility.statusCode());
        assertGatewayHeaders(addFacility);
        assertEquals(unitId, addFacility.jsonPath().getLong("id"));
        List<Integer> facilities = addFacility.jsonPath().getList("facilities.id", Integer.class);
        assertEquals(1, facilities.size());

        Response duplicateAdd = gatewayAsAdmin()
                .when()
                .post("/api/units/{unitId}/facilities/{facilityId}", unitId, facilityId);

        assertGatewayHeaders(duplicateAdd);
        assertApiError(duplicateAdd, 400, "Facility");

        Response getUnit = gatewayAsGuide()
                .when()
                .get("/api/units/{id}", unitId);

        assertEquals(200, getUnit.statusCode());
        assertGatewayHeaders(getUnit);
        assertEquals(unitId, getUnit.jsonPath().getLong("id"));
        assertEquals("CABIN", getUnit.jsonPath().getString("unitType"));
    }

    @Test
    @Order(2)
    void admin_can_search_unit_estimate_price_and_manage_availability_blocks() {
        Response searchResponse = gatewayAsGuest()
                .queryParam("city", cityName)
                .queryParam("type", "CABIN")
                .queryParam("maxPrice", "150.00")
                .queryParam("availableFrom", bookingStart.toString())
                .queryParam("availableTo", bookingEnd.toString())
                .when()
                .get("/api/units/search");

        assertEquals(200, searchResponse.statusCode());
        assertGatewayHeaders(searchResponse);
        List<Long> foundIds = searchResponse.jsonPath().getList("id", Long.class);
        assertTrue(foundIds.contains(unitId));

        Response priceEstimate = gatewayAsGuest()
                .queryParam("startDate", bookingStart.toString())
                .queryParam("endDate", bookingEnd.toString())
                .when()
                .get("/api/units/{id}/price-estimate", unitId);

        assertEquals(200, priceEstimate.statusCode());
        assertGatewayHeaders(priceEstimate);
        assertEquals(unitId, priceEstimate.jsonPath().getLong("unitId"));
        assertEquals(3, priceEstimate.jsonPath().getInt("nights"));
        assertMoneyEquals("115.00", priceEstimate.jsonPath().getString("nightlyBaseWithFacilities"));
        assertMoneyEquals("414.00", priceEstimate.jsonPath().getString("totalPrice"));

        Response blockCreate = gatewayAsAdmin()
                .body(availabilityBlockPayload(blockedStart, blockedEnd, "Live test block"))
                .when()
                .post("/api/units/{id}/availability-blocks", unitId);

        assertEquals(201, blockCreate.statusCode());
        assertGatewayHeaders(blockCreate);
        assertEquals("Live test block", blockCreate.jsonPath().getString("reason"));

        Response overlappingBlock = gatewayAsAdmin()
                .body(availabilityBlockPayload(blockedStart.plusDays(1), blockedEnd.plusDays(1), "Overlap"))
                .when()
                .post("/api/units/{id}/availability-blocks", unitId);

        assertGatewayHeaders(overlappingBlock);
        assertApiError(overlappingBlock, 400, "preklapa");

        Response blockedEstimate = gatewayAsGuest()
                .queryParam("startDate", blockedStart.toString())
                .queryParam("endDate", blockedEnd.toString())
                .when()
                .get("/api/units/{id}/price-estimate", unitId);

        assertGatewayHeaders(blockedEstimate);
        assertApiError(blockedEstimate, 400, "dostupna");

        Response invalidTypeSearch = gatewayAsGuest()
                .queryParam("type", "SPACE_SHIP")
                .when()
                .get("/api/units/search");

        assertGatewayHeaders(invalidTypeSearch);
        assertApiError(invalidTypeSearch, 400, "unitType");
    }

    @Test
    @Order(3)
    void admin_can_create_and_update_guest_and_cancellation_policy() {
        String email = uniqueValue("live.guest").toLowerCase() + "@example.com";

        Response guestCreate = gatewayAsAdmin()
                .body(guestPayload("Pera", "Peric", email, "+381641234567"))
                .when()
                .post("/api/guests");

        assertEquals(201, guestCreate.statusCode());
        assertGatewayHeaders(guestCreate);
        guestId = id(guestCreate);

        Response guestUpdate = gatewayAsAdmin()
                .body(guestPayload("Pera", "Peric-Updated", email, "+381649999999"))
                .when()
                .put("/api/guests/{id}", guestId);

        assertEquals(200, guestUpdate.statusCode());
        assertGatewayHeaders(guestUpdate);
        assertEquals("Peric-Updated", guestUpdate.jsonPath().getString("lastName"));
        assertEquals("+381649999999", guestUpdate.jsonPath().getString("phoneNumber"));

        String policyName = uniqueValue("Flexible policy");

        Response policyCreate = gatewayAsAdmin()
                .body(policyPayload(policyName, 70))
                .when()
                .post("/api/cancellation-policies");

        assertEquals(201, policyCreate.statusCode());
        assertGatewayHeaders(policyCreate);
        policyId = id(policyCreate);

        Response policyUpdate = gatewayAsAdmin()
                .body(policyPayload(policyName + " Updated", 80))
                .when()
                .put("/api/cancellation-policies/{id}", policyId);

        assertEquals(200, policyUpdate.statusCode());
        assertGatewayHeaders(policyUpdate);
        assertEquals(80, policyUpdate.jsonPath().getInt("refundPercentage"));
    }

    @Test
    @Order(4)
    void end_to_end_booking_flow_works_through_gateway() {
        Response bookingCreate = gatewayAsAdmin()
                .body(bookingPayload(
                        unitId,
                        guestId,
                        policyId,
                        bookingStart,
                        bookingEnd,
                        "115.00",
                        List.of(
                                addOnPayload("Airport shuttle", "10.00"),
                                addOnPayload("Late checkout", "5.00")
                        )
                ))
                .when()
                .post("/api/bookings");

        assertEquals(201, bookingCreate.statusCode());
        assertGatewayHeaders(bookingCreate);
        bookingId = id(bookingCreate);

        assertEquals("PENDING", bookingCreate.jsonPath().getString("status"));
        assertEquals(3, bookingCreate.jsonPath().getInt("numberOfNights"));
        assertMoneyEquals("429.00", bookingCreate.jsonPath().getString("totalPrice"));
        assertEquals(1, bookingCreate.jsonPath().getList("statusLogs.id", Integer.class).size());
        assertEquals("PENDING", bookingCreate.jsonPath().getString("statusLogs[0].newStatus"));

        Response getAsGuest = gatewayAsGuest()
                .when()
                .get("/api/bookings/{id}", bookingId);

        assertEquals(200, getAsGuest.statusCode());
        assertGatewayHeaders(getAsGuest);
        assertEquals(bookingId, getAsGuest.jsonPath().getLong("id"));

        Response guestPatchDenied = gatewayAsGuest()
                .body(bookingStatusPayload("CONFIRMED"))
                .when()
                .patch("/api/bookings/{id}/status", bookingId);

        assertGatewayHeaders(guestPatchDenied);
        assertApiError(guestPatchDenied, 403, "pristupa");

        Response invalidTransition = gatewayAsGuide()
                .body(bookingStatusPayload("COMPLETED"))
                .when()
                .patch("/api/bookings/{id}/status", bookingId);

        assertGatewayHeaders(invalidTransition);
        assertApiError(invalidTransition, 400, "PENDING");

        Response confirm = gatewayAsGuide()
                .body(bookingStatusPayload("CONFIRMED"))
                .when()
                .patch("/api/bookings/{id}/status", bookingId);

        assertEquals(200, confirm.statusCode());
        assertGatewayHeaders(confirm);
        assertEquals("CONFIRMED", confirm.jsonPath().getString("status"));
        assertEquals("CONFIRMED", confirm.jsonPath().getString("statusLogs[0].newStatus"));

        Response filteredBookings = gatewayAsGuide()
                .queryParam("unitId", unitId)
                .queryParam("status", "CONFIRMED")
                .when()
                .get("/api/bookings");

        assertEquals(200, filteredBookings.statusCode());
        assertGatewayHeaders(filteredBookings);
        List<Long> bookingIds = filteredBookings.jsonPath().getList("id", Long.class);
        assertTrue(bookingIds.contains(bookingId));

        Response complete = gatewayAsGuide()
                .body(bookingStatusPayload("COMPLETED"))
                .when()
                .patch("/api/bookings/{id}/status", bookingId);

        assertEquals(200, complete.statusCode());
        assertGatewayHeaders(complete);
        assertEquals("COMPLETED", complete.jsonPath().getString("status"));
        assertEquals("COMPLETED", complete.jsonPath().getString("statusLogs[0].newStatus"));

        Response updateCompleted = gatewayAsAdmin()
                .body(bookingPayload(
                        unitId,
                        guestId,
                        policyId,
                        bookingStart,
                        bookingEnd,
                        "115.00",
                        List.of(addOnPayload("Changed", "1.00"))
                ))
                .when()
                .put("/api/bookings/{id}", bookingId);

        assertGatewayHeaders(updateCompleted);
        assertApiError(updateCompleted, 400, "COMPLETED");

        Response deleteCompleted = gatewayAsAdmin()
                .when()
                .delete("/api/bookings/{id}", bookingId);

        assertGatewayHeaders(deleteCompleted);
        assertApiError(deleteCompleted, 400, "brisanje");
    }

    @Test
    @Order(5)
    void end_to_end_invoice_and_payment_flow_works_through_gateway() {
        Response invalidInvoice = gatewayAsAdmin()
                .body(invoicePayload(bookingId, 1L, "500.00", bookingEnd.plusDays(3)))
                .when()
                .post("/api/invoices");

        assertGatewayHeaders(invalidInvoice);
        assertApiError(invalidInvoice, 400, "Subtotal");

        Response createInvoice = gatewayAsAdmin()
                .body(invoicePayload(bookingId, 1L, "400.00", bookingEnd.plusDays(3)))
                .when()
                .post("/api/invoices");

        assertEquals(201, createInvoice.statusCode());
        assertGatewayHeaders(createInvoice);
        invoiceId = id(createInvoice);
        assertEquals("PENDING", createInvoice.jsonPath().getString("status"));
        assertMoneyEquals("480.00", createInvoice.jsonPath().getString("totalAmount"));
        assertMoneyEquals("0.00", createInvoice.jsonPath().getString("paidAmount"));
        assertMoneyEquals("480.00", createInvoice.jsonPath().getString("remainingAmount"));
        assertEquals(bookingId, createInvoice.jsonPath().getLong("bookingSummary.bookingId"));

        Response balanceBeforePayment = gatewayAsGuide()
                .when()
                .get("/api/invoices/{id}/balance", invoiceId);

        assertEquals(200, balanceBeforePayment.statusCode());
        assertGatewayHeaders(balanceBeforePayment);
        assertMoneyEquals("480.00", balanceBeforePayment.jsonPath().getString("remainingAmount"));

        firstPaymentExternalId = uniqueValue("TX-PARTIAL");

        Response partialPayment = gatewayAsGuest()
                .body(transactionPayload(1L, "100.00", firstPaymentExternalId))
                .when()
                .post("/api/invoices/{id}/transactions", invoiceId);

        assertEquals(201, partialPayment.statusCode());
        assertGatewayHeaders(partialPayment);
        assertEquals("PARTIALLY_PAID", partialPayment.jsonPath().getString("status"));
        assertMoneyEquals("100.00", partialPayment.jsonPath().getString("paidAmount"));
        assertMoneyEquals("380.00", partialPayment.jsonPath().getString("remainingAmount"));

        Response inactiveMethod = gatewayAsGuest()
                .body(transactionPayload(3L, "10.00", uniqueValue("TX-INACTIVE")))
                .when()
                .post("/api/invoices/{id}/transactions", invoiceId);

        assertGatewayHeaders(inactiveMethod);
        assertApiError(inactiveMethod, 400, "aktivna");

        Response duplicateExternalId = gatewayAsGuest()
                .body(transactionPayload(1L, "10.00", firstPaymentExternalId))
                .when()
                .post("/api/invoices/{id}/transactions", invoiceId);

        assertGatewayHeaders(duplicateExternalId);
        assertApiError(duplicateExternalId, 400, "ID");

        Response overPayment = gatewayAsGuest()
                .body(transactionPayload(1L, "381.00", uniqueValue("TX-OVERPAY")))
                .when()
                .post("/api/invoices/{id}/transactions", invoiceId);

        assertGatewayHeaders(overPayment);
        assertApiError(overPayment, 400, "dug");

        Response finalPayment = gatewayAsGuest()
                .body(transactionPayload(2L, "380.00", uniqueValue("TX-FINAL")))
                .when()
                .post("/api/invoices/{id}/transactions", invoiceId);

        assertEquals(201, finalPayment.statusCode());
        assertGatewayHeaders(finalPayment);
        assertEquals("PAID", finalPayment.jsonPath().getString("status"));
        assertMoneyEquals("480.00", finalPayment.jsonPath().getString("paidAmount"));
        assertMoneyEquals("0.00", finalPayment.jsonPath().getString("remainingAmount"));

        Response getPaidInvoice = gatewayAsGuide()
                .when()
                .get("/api/invoices/{id}", invoiceId);

        assertEquals(200, getPaidInvoice.statusCode());
        assertGatewayHeaders(getPaidInvoice);
        assertEquals("PAID", getPaidInvoice.jsonPath().getString("status"));

        Response balanceAfterPayment = gatewayAsGuide()
                .when()
                .get("/api/invoices/{id}/balance", invoiceId);

        assertEquals(200, balanceAfterPayment.statusCode());
        assertGatewayHeaders(balanceAfterPayment);
        assertMoneyEquals("0.00", balanceAfterPayment.jsonPath().getString("remainingAmount"));

        Response deletePaidInvoice = gatewayAsAdmin()
                .when()
                .delete("/api/invoices/{id}", invoiceId);

        assertGatewayHeaders(deletePaidInvoice);
        assertApiError(deletePaidInvoice, 400, "transakc");

        Response deleteGuestInUse = gatewayAsAdmin()
                .when()
                .delete("/api/guests/{id}", guestId);

        assertGatewayHeaders(deleteGuestInUse);
        assertApiError(deleteGuestInUse, 400, "rezerv");

        Response deletePolicyInUse = gatewayAsAdmin()
                .when()
                .delete("/api/cancellation-policies/{id}", policyId);

        assertGatewayHeaders(deletePolicyInUse);
        assertApiError(deletePolicyInUse, 400, "rezerv");
    }
}