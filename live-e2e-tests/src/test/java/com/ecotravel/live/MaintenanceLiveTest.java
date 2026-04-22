package com.ecotravel.live;

import io.restassured.response.Response;
import org.junit.jupiter.api.*;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class MaintenanceLiveTest extends BaseLiveTest {

    private Long electricalWorkerId;
    private Long hygieneWorkerId;
    private Long taskId;
    private Long workOrderId;

    private LocalDateTime maintenanceDay;
    private LocalDateTime degradedScenarioDay;

    @BeforeAll
    void initDates() {
        maintenanceDay = futureDateTime(15, 9);
        degradedScenarioDay = futureDateTime(16, 11);
    }

    @AfterAll
    void alwaysDisableAccommodationFailureModeAtEnd() {
        if (CONFIG.enableFailureScenarios()) {
            directAccommodation()
                    .when()
                    .post("/api/internal/simulation/failure/{enabled}", false);
        }
    }

    @Test
    @Order(1)
    void admin_can_create_workers_and_task() {
        Response electricalWorker = gatewayAsAdmin()
                .body(workerPayload("Milan", "Elektric", "Elektricar"))
                .when()
                .post("/api/workers");

        assertEquals(201, electricalWorker.statusCode());
        assertGatewayHeaders(electricalWorker);
        electricalWorkerId = id(electricalWorker);

        Response hygieneWorker = gatewayAsAdmin()
                .body(workerPayload("Sofija", "Cistac", "Higijenicar"))
                .when()
                .post("/api/workers");

        assertEquals(201, hygieneWorker.statusCode());
        assertGatewayHeaders(hygieneWorker);
        hygieneWorkerId = id(hygieneWorker);

        Response taskCreate = gatewayAsAdmin()
                .body(taskPayload("Popravka klime", 2))
                .when()
                .post("/api/tasks");

        assertEquals(201, taskCreate.statusCode());
        assertGatewayHeaders(taskCreate);
        taskId = id(taskCreate);
    }

    @Test
    @Order(2)
    void work_order_with_incompatible_worker_is_rejected() {
        Response create = gatewayAsAdmin()
                .body(workOrderPayload(
                        1L,
                        hygieneWorkerId,
                        taskId,
                        maintenanceDay,
                        "This should fail because task requires electrician"
                ))
                .when()
                .post("/api/work-orders");

        assertGatewayHeaders(create);
        assertApiError(create, 400, "zahteva");
    }

    @Test
    @Order(3)
    void valid_work_order_flow_and_history_work_live() {
        Response create = gatewayAsAdmin()
                .body(workOrderPayload(
                        1L,
                        electricalWorkerId,
                        taskId,
                        maintenanceDay,
                        "Live maintenance flow"
                ))
                .when()
                .post("/api/work-orders");

        assertEquals(201, create.statusCode());
        assertGatewayHeaders(create);
        workOrderId = id(create);
        assertEquals("PENDING", create.jsonPath().getString("status"));

        Response overview = gatewayAsGuide()
                .when()
                .get("/api/work-orders/{id}/overview", workOrderId);

        assertEquals(200, overview.statusCode());
        assertGatewayHeaders(overview);
        assertFalse(overview.jsonPath().getBoolean("degradedMode"));
        assertFalse(overview.jsonPath().getBoolean("unit.fallback"));
        assertFalse(overview.jsonPath().getBoolean("pricePreview.fallback"));

        Response filter = gatewayAsGuide()
                .queryParam("status", "PENDING")
                .queryParam("workerId", electricalWorkerId)
                .queryParam("unitId", 1L)
                .when()
                .get("/api/work-orders");

        assertEquals(200, filter.statusCode());
        assertGatewayHeaders(filter);
        List<Long> ids = filter.jsonPath().getList("id", Long.class);
        assertTrue(ids.contains(workOrderId));

        Response inProgress = gatewayAsGuide()
                .body(bookingStatusPayload("IN_PROGRESS"))
                .when()
                .put("/api/work-orders/{id}/status", workOrderId);

        assertEquals(200, inProgress.statusCode());
        assertGatewayHeaders(inProgress);
        assertEquals("IN_PROGRESS", inProgress.jsonPath().getString("status"));

        Response completed = gatewayAsGuide()
                .body(bookingStatusPayload("COMPLETED"))
                .when()
                .put("/api/work-orders/{id}/status", workOrderId);

        assertEquals(200, completed.statusCode());
        assertGatewayHeaders(completed);
        assertEquals("COMPLETED", completed.jsonPath().getString("status"));

        Response history = gatewayAsGuide()
                .when()
                .get("/api/units/{unitId}/maintenance-history", 1L);

        assertEquals(200, history.statusCode());
        assertGatewayHeaders(history);
        List<Long> workOrderIds = history.jsonPath().getList("workOrderId", Long.class);
        assertTrue(workOrderIds.contains(workOrderId));

        Response analyticsWorkers = gatewayAsGuide()
                .when()
                .get("/api/analytics/workers/load");

        assertEquals(200, analyticsWorkers.statusCode());
        assertGatewayHeaders(analyticsWorkers);
        assertFalse(analyticsWorkers.jsonPath().getList("workerId", Integer.class).isEmpty());

        Response analyticsUnits = gatewayAsGuide()
                .when()
                .get("/api/analytics/units/maintenance-summary");

        assertEquals(200, analyticsUnits.statusCode());
        assertGatewayHeaders(analyticsUnits);
        assertFalse(analyticsUnits.jsonPath().getList("unitId", Integer.class).isEmpty());

        Response assignOnCompleted = gatewayAsAdmin()
                .when()
                .put("/api/work-orders/{id}/assign-worker/{workerId}", workOrderId, hygieneWorkerId);

        assertGatewayHeaders(assignOnCompleted);
        assertApiError(assignOnCompleted, 400, "Completed");
    }

    @Test
    @Order(4)
    void overview_can_return_degraded_mode_when_accommodation_service_is_forced_down() {
        Assumptions.assumeTrue(
                CONFIG.enableFailureScenarios(),
                "Set -Dlive.test.enable.failure-scenarios=true to enable this test."
        );

        Response create = gatewayAsAdmin()
                .body(workOrderPayload(
                        2L,
                        electricalWorkerId,
                        taskId,
                        degradedScenarioDay,
                        "Degraded mode scenario"
                ))
                .when()
                .post("/api/work-orders");

        assertEquals(201, create.statusCode());
        assertGatewayHeaders(create);
        Long degradedWorkOrderId = id(create);

        Response toggleOn = directAccommodation()
                .when()
                .post("/api/internal/simulation/failure/{enabled}", true);

        assertEquals(200, toggleOn.statusCode());
        assertServiceTraceHeader(toggleOn);
        assertTrue(toggleOn.jsonPath().getBoolean("failureModeEnabled"));

        try {
            Response overview = gatewayAsGuide()
                    .when()
                    .get("/api/work-orders/{id}/overview", degradedWorkOrderId);

            assertEquals(200, overview.statusCode());
            assertGatewayHeaders(overview);
            assertTrue(overview.jsonPath().getBoolean("degradedMode"));
            assertTrue(overview.jsonPath().getBoolean("unit.fallback"));
            assertTrue(overview.jsonPath().getBoolean("pricePreview.fallback"));
            assertTrue(overview.jsonPath().getString("message").toLowerCase().contains("degraded"));

            Response createWhileDown = gatewayAsAdmin()
                    .body(workOrderPayload(
                            2L,
                            electricalWorkerId,
                            taskId,
                            futureDateTime(17, 10),
                            "Create during outage"
                    ))
                    .when()
                    .post("/api/work-orders");

            assertGatewayHeaders(createWhileDown);
            assertApiError(createWhileDown, 400, "Nije");
        } finally {
            Response toggleOff = directAccommodation()
                    .when()
                    .post("/api/internal/simulation/failure/{enabled}", false);

            assertEquals(200, toggleOff.statusCode());
            assertServiceTraceHeader(toggleOff);
            assertFalse(toggleOff.jsonPath().getBoolean("failureModeEnabled"));
        }
    }
}