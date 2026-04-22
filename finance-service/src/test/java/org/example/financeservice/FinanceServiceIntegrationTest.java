package org.example.financeservice;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.example.financeservice.dto.response.*;
import org.example.financeservice.enums.InvoiceStatus;
import org.example.financeservice.exception.RemoteServerException;
import org.example.financeservice.feign.BookingClient;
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
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class FinanceServiceIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @MockBean BookingClient bookingClient;

    @BeforeEach
    void resetMocks() {
        org.mockito.Mockito.reset(bookingClient);
    }

    @Test
    void shouldCreateInvoiceReadBalanceAndProcessTransactions() throws Exception {
        Long bookingId = 1L;
        LocalDate bookingEnd = LocalDate.now().plusDays(12);
        stubBookingHealthy(bookingId, "CONFIRMED", new BigDecimal("500.00"), bookingEnd);

        MvcResult createResult = mockMvc.perform(post("/api/invoices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "bookingId", bookingId,
                                "taxRateId", 1,
                                "subtotal", new BigDecimal("400.00"),
                                "dueDate", bookingEnd.plusDays(2).toString()
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.bookingId").value(1))
                .andExpect(jsonPath("$.taxRate.taxName").value("PDV"))
                .andExpect(jsonPath("$.totalAmount").value(480.00))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn();

        Long invoiceId = readId(createResult);

        mockMvc.perform(get("/api/invoices/{id}/balance", invoiceId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.invoiceId").value(invoiceId))
                .andExpect(jsonPath("$.paidAmount").value(0.00))
                .andExpect(jsonPath("$.remainingAmount").value(480.00));

        mockMvc.perform(post("/api/invoices/{id}/transactions", invoiceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "paymentMethodId", 1,
                                "amount", new BigDecimal("200.00"),
                                "externalTransactionId", "TX-1001"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PARTIALLY_PAID"))
                .andExpect(jsonPath("$.paidAmount").value(200.00))
                .andExpect(jsonPath("$.remainingAmount").value(280.00));

        mockMvc.perform(post("/api/invoices/{id}/transactions", invoiceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "paymentMethodId", 1,
                                "amount", new BigDecimal("280.00"),
                                "externalTransactionId", "TX-1002"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PAID"))
                .andExpect(jsonPath("$.paidAmount").value(480.00))
                .andExpect(jsonPath("$.remainingAmount").value(0.00))
                .andExpect(jsonPath("$.transactions.length()").value(2));

        mockMvc.perform(get("/api/invoices/{id}", invoiceId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAID"));
    }

    @Test
    void shouldUpdateAndDeleteInvoiceWithoutTransactions() throws Exception {
        Long bookingId = 2L;
        LocalDate bookingEnd = LocalDate.now().plusDays(20);
        stubBookingHealthy(bookingId, "CONFIRMED", new BigDecimal("600.00"), bookingEnd);

        Long invoiceId = readId(mockMvc.perform(post("/api/invoices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "bookingId", bookingId,
                                "taxRateId", 1,
                                "subtotal", new BigDecimal("300.00"),
                                "dueDate", bookingEnd.plusDays(2).toString()
                        ))))
                .andExpect(status().isCreated())
                .andReturn());

        mockMvc.perform(put("/api/invoices/{id}", invoiceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "taxRateId", 2,
                                "subtotal", new BigDecimal("320.00"),
                                "dueDate", bookingEnd.plusDays(3).toString()
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.taxRate.taxName").value("Boravisna taksa"))
                .andExpect(jsonPath("$.totalAmount").value(336.00));

        mockMvc.perform(delete("/api/invoices/{id}", invoiceId))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldRejectInvoiceCreationForCancelledBooking() throws Exception {
        Long bookingId = 3L;
        LocalDate bookingEnd = LocalDate.now().plusDays(10);

        given(bookingClient.existsBooking(bookingId))
                .willReturn(RemoteBookingExistsResponse.builder()
                        .bookingId(bookingId)
                        .exists(true)
                        .serviceAvailable(true)
                        .message("exists")
                        .build());

        given(bookingClient.getBookingFinancialDetails(bookingId))
                .willReturn(RemoteBookingFinancialDetailsResponse.builder()
                        .bookingId(bookingId)
                        .guestId(1L)
                        .unitId(1L)
                        .startDate(LocalDate.now().plusDays(8))
                        .endDate(bookingEnd)
                        .totalPrice(new BigDecimal("300.00"))
                        .status("CANCELLED")
                        .serviceAvailable(true)
                        .message("cancelled")
                        .build());

        mockMvc.perform(post("/api/invoices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "bookingId", bookingId,
                                "taxRateId", 1,
                                "subtotal", new BigDecimal("200.00"),
                                "dueDate", bookingEnd.plusDays(2).toString()
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("otkazanu rezervaciju")));
    }

    @Test
    void shouldRejectInvoiceCreationWhenBookingServiceUnavailable() throws Exception {
        Long bookingId = 77L;

        given(bookingClient.existsBooking(bookingId))
                .willReturn(RemoteBookingExistsResponse.builder()
                        .bookingId(bookingId)
                        .exists(false)
                        .serviceAvailable(false)
                        .message("Booking servis je trenutno nedostupan.")
                        .build());

        mockMvc.perform(post("/api/invoices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "bookingId", bookingId,
                                "taxRateId", 1,
                                "subtotal", new BigDecimal("200.00"),
                                "dueDate", LocalDate.now().plusDays(20).toString()
                        ))))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value("Booking servis je trenutno nedostupan."));
    }

    @Test
    void shouldRejectInactivePaymentMethodAndOverpayment() throws Exception {
        Long bookingId = 4L;
        LocalDate bookingEnd = LocalDate.now().plusDays(22);
        stubBookingHealthy(bookingId, "CONFIRMED", new BigDecimal("500.00"), bookingEnd);

        Long invoiceId = readId(mockMvc.perform(post("/api/invoices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "bookingId", bookingId,
                                "taxRateId", 1,
                                "subtotal", new BigDecimal("300.00"),
                                "dueDate", bookingEnd.plusDays(2).toString()
                        ))))
                .andExpect(status().isCreated())
                .andReturn());

        mockMvc.perform(post("/api/invoices/{id}/transactions", invoiceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "paymentMethodId", 3,
                                "amount", new BigDecimal("20.00"),
                                "externalTransactionId", "TX-INACTIVE"
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("nije aktivna")));

        mockMvc.perform(post("/api/invoices/{id}/transactions", invoiceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "paymentMethodId", 1,
                                "amount", new BigDecimal("1000.00"),
                                "externalTransactionId", "TX-TOO-MUCH"
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("preostali dug")));
    }

    @Test
    void shouldCreateUpdateFilterAndDeletePaymentMethod() throws Exception {
        MvcResult createResult = mockMvc.perform(post("/api/payment-methods")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("methodName", " PayPal "))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.active").value(true))
                .andReturn();

        Long methodId = readId(createResult);

        mockMvc.perform(patch("/api/payment-methods/{id}/status", methodId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("active", false))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));

        mockMvc.perform(get("/api/payment-methods")
                        .param("activeOnly", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].methodName", hasItem("PayPal")));

        mockMvc.perform(put("/api/payment-methods/{id}", methodId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("methodName", "PayPal Express"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.methodName").value("PayPal Express"));

        mockMvc.perform(delete("/api/payment-methods/{id}", methodId))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldRejectDeletingPaymentMethodUsedByTransaction() throws Exception {
        Long bookingId = 5L;
        LocalDate bookingEnd = LocalDate.now().plusDays(24);
        stubBookingHealthy(bookingId, "CONFIRMED", new BigDecimal("400.00"), bookingEnd);

        Long invoiceId = readId(mockMvc.perform(post("/api/invoices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "bookingId", bookingId,
                                "taxRateId", 1,
                                "subtotal", new BigDecimal("200.00"),
                                "dueDate", bookingEnd.plusDays(2).toString()
                        ))))
                .andExpect(status().isCreated())
                .andReturn());

        mockMvc.perform(post("/api/invoices/{id}/transactions", invoiceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "paymentMethodId", 1,
                                "amount", new BigDecimal("50.00"),
                                "externalTransactionId", "PM-LOCK-1"
                        ))))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/payment-methods/{id}", 1L))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("povezana sa transakcijama")));
    }

    @Test
    void shouldCreateUpdateAndDeleteTaxRate() throws Exception {
        MvcResult createResult = mockMvc.perform(post("/api/tax-rates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "taxName", " Lokalni porez ",
                                "percentage", new BigDecimal("7.50")
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.taxName").value("Lokalni porez"))
                .andReturn();

        Long taxId = readId(createResult);

        mockMvc.perform(put("/api/tax-rates/{id}", taxId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "taxName", "Lokalni porez v2",
                                "percentage", new BigDecimal("8.00")
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.percentage").value(8.00));

        mockMvc.perform(get("/api/tax-rates"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].taxName", hasItem("Lokalni porez v2")));

        mockMvc.perform(delete("/api/tax-rates/{id}", taxId))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldRejectDeletingTaxRateUsedByInvoice() throws Exception {
        Long bookingId = 6L;
        LocalDate bookingEnd = LocalDate.now().plusDays(18);
        stubBookingHealthy(bookingId, "CONFIRMED", new BigDecimal("400.00"), bookingEnd);

        mockMvc.perform(post("/api/invoices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "bookingId", bookingId,
                                "taxRateId", 1,
                                "subtotal", new BigDecimal("200.00"),
                                "dueDate", bookingEnd.plusDays(2).toString()
                        ))))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/tax-rates/{id}", 1L))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("povezana sa računima")));
    }

    @Test
    void shouldFilterInvoices() throws Exception {
        Long bookingA = 11L;
        Long bookingB = 12L;
        LocalDate end = LocalDate.now().plusDays(15);
        stubBookingHealthy(bookingA, "CONFIRMED", new BigDecimal("500.00"), end);
        stubBookingHealthy(bookingB, "CONFIRMED", new BigDecimal("500.00"), end.plusDays(2));

        mockMvc.perform(post("/api/invoices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "bookingId", bookingA,
                                "taxRateId", 1,
                                "subtotal", new BigDecimal("100.00"),
                                "dueDate", end.plusDays(1).toString()
                        ))))
                .andExpect(status().isCreated());

        Long invoiceId = readId(mockMvc.perform(post("/api/invoices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "bookingId", bookingB,
                                "taxRateId", 1,
                                "subtotal", new BigDecimal("200.00"),
                                "dueDate", end.plusDays(3).toString()
                        ))))
                .andExpect(status().isCreated())
                .andReturn());

        mockMvc.perform(post("/api/invoices/{id}/transactions", invoiceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "paymentMethodId", 1,
                                "amount", new BigDecimal("50.00"),
                                "externalTransactionId", "FILTER-TX-1"
                        ))))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/invoices")
                        .param("bookingId", bookingB.toString())
                        .param("status", InvoiceStatus.PARTIALLY_PAID.name()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].bookingId").value(12))
                .andExpect(jsonPath("$[0].status").value("PARTIALLY_PAID"));
    }

    private void stubBookingHealthy(Long bookingId, String status, BigDecimal totalPrice, LocalDate bookingEnd) {
        given(bookingClient.existsBooking(bookingId))
                .willReturn(RemoteBookingExistsResponse.builder()
                        .bookingId(bookingId)
                        .exists(true)
                        .serviceAvailable(true)
                        .message("exists")
                        .build());

        given(bookingClient.getBookingFinancialDetails(bookingId))
                .willReturn(RemoteBookingFinancialDetailsResponse.builder()
                        .bookingId(bookingId)
                        .guestId(1L)
                        .unitId(10L)
                        .startDate(bookingEnd.minusDays(3))
                        .endDate(bookingEnd)
                        .totalPrice(totalPrice)
                        .status(status)
                        .serviceAvailable(true)
                        .message("ok")
                        .build());

        given(bookingClient.getBookingSummary(bookingId))
                .willReturn(RemoteBookingSummaryResponse.builder()
                        .bookingId(bookingId)
                        .guestId(1L)
                        .guestFullName("Marko Markovic")
                        .unitId(10L)
                        .status(status)
                        .serviceAvailable(true)
                        .message("ok")
                        .build());
    }

    private String json(Object value) throws Exception {
        return objectMapper.writeValueAsString(value);
    }

    private Long readId(MvcResult result) throws Exception {
        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        return root.get("id").asLong();
    }
}