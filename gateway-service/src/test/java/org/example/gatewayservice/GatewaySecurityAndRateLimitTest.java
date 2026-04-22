package org.example.gatewayservice;

import com.sun.net.httpserver.HttpServer;
import org.example.gatewayservice.dto.AuthValidationResponse;
import org.example.gatewayservice.service.AuthServiceClient;
import org.junit.jupiter.api.*;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
@ActiveProfiles("test")
class GatewaySecurityAndRateLimitTest {

    private static HttpServer downstreamServer;
    private static int downstreamPort;

    @Autowired WebTestClient webTestClient;

    @MockBean AuthServiceClient authServiceClient;

    @BeforeAll
    static void startDownstreamServer() throws IOException {
        downstreamServer = HttpServer.create(new InetSocketAddress(0), 0);
        downstreamPort = downstreamServer.getAddress().getPort();

        downstreamServer.createContext("/api/test/secure", exchange -> {
            String body = """
                    {
                      "path":"%s",
                      "traceId":"%s",
                      "user":"%s",
                      "roles":"%s",
                      "apiKey":"%s"
                    }
                    """.formatted(
                    exchange.getRequestURI().getPath(),
                    first(exchange, "X-Trace-Id"),
                    first(exchange, "X-Authenticated-User"),
                    first(exchange, "X-User-Roles"),
                    first(exchange, "X-API-KEY")
            );
            writeJson(exchange, 200, body);
        });

        downstreamServer.createContext("/api/test/limited", exchange -> {
            writeJson(exchange, 200, "{\"ok\":true}");
        });

        downstreamServer.start();
    }

    @AfterAll
    static void stopDownstreamServer() {
        if (downstreamServer != null) {
            downstreamServer.stop(0);
        }
    }

    @DynamicPropertySource
    static void registerProps(DynamicPropertyRegistry registry) {
        registry.add("spring.cloud.gateway.routes[0].id", () -> "test-route");
        registry.add("spring.cloud.gateway.routes[0].uri", () -> "http://localhost:" + downstreamPort);
        registry.add("spring.cloud.gateway.routes[0].predicates[0]", () -> "Path=/api/test/**");

        registry.add("gateway.security.rules[0].path-pattern", () -> "/actuator/health");
        registry.add("gateway.security.rules[0].methods[0]", () -> "GET");
        registry.add("gateway.security.rules[0].public-route", () -> "true");

        registry.add("gateway.security.rules[1].path-pattern", () -> "/api/test/secure");
        registry.add("gateway.security.rules[1].methods[0]", () -> "GET");
        registry.add("gateway.security.rules[1].required-roles[0]", () -> "ADMIN");

        registry.add("gateway.security.rules[2].path-pattern", () -> "/api/test/limited");
        registry.add("gateway.security.rules[2].methods[0]", () -> "POST");
        registry.add("gateway.security.rules[2].required-roles[0]", () -> "ADMIN");

        registry.add("gateway.rate-limit.rules[0].path-pattern", () -> "/api/test/limited");
        registry.add("gateway.rate-limit.rules[0].methods[0]", () -> "POST");
        registry.add("gateway.rate-limit.rules[0].max-requests", () -> "2");
        registry.add("gateway.rate-limit.rules[0].window-seconds", () -> "60");
    }

    @BeforeEach
    void resetMock() {
        Mockito.reset(authServiceClient);
    }

    @Test
    void shouldAllowPublicHealthWithoutAuth() {
        clearInvocations(authServiceClient);

        webTestClient.get()
                .uri("/actuator/health")
                .exchange()
                .expectStatus().isOk();

        verifyNoInteractions(authServiceClient);
    }

    @Test
    void shouldRejectProtectedRouteWithoutApiKey() {
        webTestClient.get()
                .uri("/api/test/secure")
                .exchange()
                .expectStatus().isUnauthorized()
                .expectBody()
                .jsonPath("$.message").isEqualTo("X-API-KEY zaglavlje je obavezno.");
    }

    @Test
    void shouldRejectWhenRoleIsInsufficient() {
        given(authServiceClient.validate(anyString(), anyString()))
                .willReturn(Mono.just(auth("guest", List.of("GUEST"), true)));

        webTestClient.get()
                .uri("/api/test/secure")
                .header("X-API-KEY", "GUEST-KEY")
                .exchange()
                .expectStatus().isForbidden()
                .expectBody()
                .jsonPath("$.message").isEqualTo("Korisnik nema odgovarajuca prava pristupa.");
    }

    @Test
    void shouldAuthorizeAndPropagateHeadersToDownstream() {
        given(authServiceClient.validate(anyString(), anyString()))
                .willReturn(Mono.just(auth("admin", List.of("ADMIN", "GUIDE"), true)));

        webTestClient.get()
                .uri("/api/test/secure")
                .header("X-API-KEY", "ADMIN-KEY")
                .header("X-Trace-Id", "trace-gateway-1")
                .exchange()
                .expectStatus().isOk()
                .expectHeader().valueEquals("X-Trace-Id", "trace-gateway-1")
                .expectHeader().exists("X-Response-Time-Ms")
                .expectHeader().valueEquals("X-Eco-Status", "OPERATIONAL")
                .expectBody()
                .jsonPath("$.traceId").isEqualTo("trace-gateway-1")
                .jsonPath("$.user").isEqualTo("admin")
                .jsonPath("$.roles").isEqualTo("ADMIN,GUIDE")
                .jsonPath("$.apiKey").isEqualTo("ADMIN-KEY");
    }

    @Test
    void shouldApplyRateLimitToProtectedRoute() {
        given(authServiceClient.validate(anyString(), anyString()))
                .willReturn(Mono.just(auth("admin", List.of("ADMIN"), true)));

        webTestClient.post()
                .uri("/api/test/limited")
                .header("X-API-KEY", "LIMIT-KEY")
                .exchange()
                .expectStatus().isOk();

        webTestClient.post()
                .uri("/api/test/limited")
                .header("X-API-KEY", "LIMIT-KEY")
                .exchange()
                .expectStatus().isOk();

        webTestClient.post()
                .uri("/api/test/limited")
                .header("X-API-KEY", "LIMIT-KEY")
                .exchange()
                .expectStatus().isEqualTo(429)
                .expectHeader().exists("Retry-After")
                .expectBody()
                .jsonPath("$.message").isEqualTo("Prekoracen je dozvoljeni broj zahteva u kratkom vremenskom periodu.");
    }

    private static AuthValidationResponse auth(String username, List<String> roles, boolean authenticated) {
        AuthValidationResponse response = new AuthValidationResponse();
        response.setAuthenticated(authenticated);
        response.setUserId(1L);
        response.setUsername(username);
        response.setRoles(roles);
        response.setMessage("ok");
        return response;
    }

    private static String first(com.sun.net.httpserver.HttpExchange exchange, String name) {
        return exchange.getRequestHeaders().getFirst(name);
    }

    private static void writeJson(com.sun.net.httpserver.HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}