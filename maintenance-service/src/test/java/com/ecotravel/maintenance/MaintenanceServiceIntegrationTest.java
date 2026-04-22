package com.ecotravel.maintenance;

import com.ecotravel.maintenance.client.AccommodationClient;
import com.ecotravel.maintenance.dto.response.remote.RemoteAvailabilityResponse;
import com.ecotravel.maintenance.dto.response.remote.RemotePricePreviewResponse;
import com.ecotravel.maintenance.dto.response.remote.RemoteUnitSummaryResponse;
import com.ecotravel.maintenance.entity.*;
import com.ecotravel.maintenance.exception.RemoteServerException;
import com.ecotravel.maintenance.repository.MaintenanceTaskRepository;
import com.ecotravel.maintenance.repository.WorkOrderRepository;
import com.ecotravel.maintenance.repository.WorkerRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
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
import java.time.LocalDateTime;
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
class MaintenanceServiceIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired WorkerRepository workerRepository;
    @Autowired MaintenanceTaskRepository taskRepository;
    @Autowired WorkOrderRepository workOrderRepository;

    @MockBean AccommodationClient accommodationClient;

    @BeforeEach
    void resetMocks() {
        org.mockito.Mockito.reset(accommodationClient);
    }

    @Test
    void shouldCreateAndListWorkersAndTasks() throws Exception {
        mockMvc.perform(post("/api/workers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "firstName", "Petar",
                                "lastName", "Petrović",
                                "speciality", "Vodoinstalater"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.speciality").value("Vodoinstalater"));

        mockMvc.perform(get("/api/workers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].firstName", hasItem("Petar")));

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "taskName", "Popravka brave",
                                "estimatedDurationHours", 2
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estimatedDurationHours").value(2));

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].taskName", hasItem("Popravka brave")));
    }

    @Test
    void shouldCreateWorkOrderWhenRemoteUnitAndWorkerValidationPass() throws Exception {
        Long unitId = 99L;
        LocalDateTime scheduledFor = LocalDateTime.now().plusDays(2).withHour(9).withMinute(0);

        stubAccommodationReady(unitId, scheduledFor.toLocalDate());

        mockMvc.perform(post("/api/work-orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "unitId", unitId,
                                "workerId", 1,
                                "taskId", 2,
                                "scheduledFor", scheduledFor.toString(),
                                "notes", "Hitna intervencija"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.unitId").value(99))
                .andExpect(jsonPath("$.worker.id").value(1))
                .andExpect(jsonPath("$.task.id").value(2))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void shouldRejectWorkOrderWhenAccommodationFallsBackDuringWrite() throws Exception {
        Long unitId = 88L;
        LocalDateTime scheduledFor = LocalDateTime.now().plusDays(3).withHour(10).withMinute(0);

        given(accommodationClient.getUnitSummary(unitId))
                .willThrow(new RemoteServerException(HttpStatus.SERVICE_UNAVAILABLE, "down"));
        given(accommodationClient.checkAvailability(eq(unitId), any(), any()))
                .willThrow(new RemoteServerException(HttpStatus.SERVICE_UNAVAILABLE, "down"));

        mockMvc.perform(post("/api/work-orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "unitId", unitId,
                                "workerId", 1,
                                "taskId", 2,
                                "scheduledFor", scheduledFor.toString(),
                                "notes", "Fallback should block write"
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("nije moguće kreirati")));
    }

    @Test
    void shouldRejectWorkerTaskMismatch() throws Exception {
        Long unitId = 100L;
        LocalDateTime scheduledFor = LocalDateTime.now().plusDays(4).withHour(11).withMinute(0);

        stubAccommodationReady(unitId, scheduledFor.toLocalDate());

        mockMvc.perform(post("/api/work-orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "unitId", unitId,
                                "workerId", 2,
                                "taskId", 2,
                                "scheduledFor", scheduledFor.toString(),
                                "notes", "Wrong worker speciality"
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("zahteva električara")));
    }

    @Test
    void shouldRejectDuplicateOpenOrderForSameUnitAndTaskSameDay() throws Exception {
        LocalDateTime scheduledFor = LocalDateTime.now().plusDays(5).withHour(9).withMinute(0);
        stubAccommodationReady(777L, scheduledFor.toLocalDate());

        Worker worker = workerRepository.findById(1L).orElseThrow();
        MaintenanceTask task = taskRepository.findById(2L).orElseThrow();

        workOrderRepository.save(new WorkOrder(
                777L, worker, task, WorkOrderStatus.PENDING, scheduledFor.minusHours(1), "Existing order"
        ));

        mockMvc.perform(post("/api/work-orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "unitId", 777,
                                "workerId", 1,
                                "taskId", 2,
                                "scheduledFor", scheduledFor.toString(),
                                "notes", "Should fail duplicate"
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("već postoji otvoren nalog")));
    }

    @Test
    void shouldRejectWorkerCapacityAboveThreeActiveOrdersPerDay() throws Exception {
        LocalDateTime scheduledFor = LocalDateTime.now().plusDays(6).withHour(8).withMinute(0);
        stubAccommodationReady(900L, scheduledFor.toLocalDate());

        Worker worker = workerRepository.findById(1L).orElseThrow();
        MaintenanceTask task = taskRepository.findById(2L).orElseThrow();

        workOrderRepository.save(new WorkOrder(901L, worker, task, WorkOrderStatus.PENDING, scheduledFor.minusHours(2), "1"));
        workOrderRepository.save(new WorkOrder(902L, worker, task, WorkOrderStatus.PENDING, scheduledFor.minusHours(1), "2"));
        workOrderRepository.save(new WorkOrder(903L, worker, task, WorkOrderStatus.IN_PROGRESS, scheduledFor.plusHours(1), "3"));

        mockMvc.perform(post("/api/work-orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "unitId", 900,
                                "workerId", 1,
                                "taskId", 2,
                                "scheduledFor", scheduledFor.toString(),
                                "notes", "Capacity exceeded"
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("maksimalan broj aktivnih naloga")));
    }

    @Test
    void shouldUpdateStatusCreateMaintenanceLogAndReturnHistory() throws Exception {
        LocalDateTime scheduledFor = LocalDateTime.now().plusDays(2).withHour(14).withMinute(0);
        Worker worker = workerRepository.findById(1L).orElseThrow();
        MaintenanceTask task = taskRepository.findById(2L).orElseThrow();
        WorkOrder order = workOrderRepository.save(
                new WorkOrder(501L, worker, task, WorkOrderStatus.PENDING, scheduledFor, "Finish and log")
        );

        mockMvc.perform(put("/api/work-orders/{id}/status", order.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("status", "COMPLETED"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.completionDate").isNotEmpty());

        mockMvc.perform(get("/api/units/{unitId}/maintenance-history", 501))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].workOrderId").value(order.getId()))
                .andExpect(jsonPath("$[0].taskPerformed").value(task.getTaskName()));
    }

    @Test
    void shouldAssignDifferentWorkerForGenericTask() throws Exception {
        MaintenanceTask genericTask = taskRepository.save(new MaintenanceTask("Inspekcija sobe", 1));
        Worker worker1 = workerRepository.findById(1L).orElseThrow();
        Worker worker2 = workerRepository.findById(2L).orElseThrow();

        WorkOrder order = workOrderRepository.save(
                new WorkOrder(601L, worker1, genericTask, WorkOrderStatus.PENDING,
                        LocalDateTime.now().plusDays(3).withHour(12), "Generic task")
        );

        mockMvc.perform(put("/api/work-orders/{id}/assign-worker/{workerId}", order.getId(), worker2.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.worker.id").value(worker2.getId()));
    }

    @Test
    void shouldReturnOverviewInDegradedModeWhenAccommodationUnavailable() throws Exception {
        Worker worker = workerRepository.findById(1L).orElseThrow();
        MaintenanceTask task = taskRepository.findById(2L).orElseThrow();
        WorkOrder order = workOrderRepository.save(
                new WorkOrder(700L, worker, task, WorkOrderStatus.PENDING,
                        LocalDateTime.now().plusDays(1).withHour(10), "Overview degraded")
        );

        given(accommodationClient.getUnitSummary(700L))
                .willThrow(new RemoteServerException(HttpStatus.SERVICE_UNAVAILABLE, "down"));
        given(accommodationClient.getPricePreview(eq(700L), any(), any()))
                .willThrow(new RemoteServerException(HttpStatus.SERVICE_UNAVAILABLE, "down"));

        mockMvc.perform(get("/api/work-orders/{id}/overview", order.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.degradedMode").value(true))
                .andExpect(jsonPath("$.unit.source").value("FALLBACK"))
                .andExpect(jsonPath("$.pricePreview.source").value("FALLBACK"));
    }

    @Test
    void shouldFilterOrdersAndRejectUnknownStatus() throws Exception {
        mockMvc.perform(get("/api/work-orders")
                        .param("status", "PENDING"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/work-orders")
                        .param("status", "UNKNOWN_STATUS"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("Nepoznat status")));
    }

    @Test
    void shouldReturnAnalytics() throws Exception {
        mockMvc.perform(get("/api/analytics/workers/load"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(greaterThanOrEqualTo(1)));

        mockMvc.perform(get("/api/analytics/units/maintenance-summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(greaterThanOrEqualTo(1)));
    }

    private void stubAccommodationReady(Long unitId, LocalDate day) {
        given(accommodationClient.getUnitSummary(unitId))
                .willReturn(new RemoteUnitSummaryResponse(
                        unitId, "Unit " + unitId, "Test City", "CABIN",
                        new BigDecimal("100.00"), true, false, "LIVE", "ok"
                ));
        given(accommodationClient.checkAvailability(unitId, day, day.plusDays(1)))
                .willReturn(new RemoteAvailabilityResponse(
                        unitId, day, day.plusDays(1), true, false, "LIVE", "available"
                ));
        given(accommodationClient.getPricePreview(unitId, day, day.plusDays(1)))
                .willReturn(new RemotePricePreviewResponse(
                        unitId, day, day.plusDays(1), 1L,
                        new BigDecimal("100.00"), new BigDecimal("100.00"),
                        false, "LIVE", "preview"
                ));
    }

    private String json(Object value) throws Exception {
        return objectMapper.writeValueAsString(value);
    }

    private Long readId(MvcResult result) throws Exception {
        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        return root.get("id").asLong();
    }
}