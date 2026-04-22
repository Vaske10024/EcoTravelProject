package com.ecotravel.live;

public record LiveTestConfig(
        String gatewayBaseUrl,
        String authBaseUrl,
        String accommodationBaseUrl,
        String bookingBaseUrl,
        String financeBaseUrl,
        String maintenanceBaseUrl,
        String adminApiKey,
        String guideApiKey,
        String guestApiKey,
        boolean enableRateLimitTests,
        boolean enableFailureScenarios
) {
    public static LiveTestConfig load() {
        return new LiveTestConfig(
                resolve("gateway.base-url", "GATEWAY_BASE_URL", "http://localhost:8080"),
                resolve("auth.base-url", "AUTH_BASE_URL", "http://localhost:8089"),
                resolve("accommodation.base-url", "ACCOMMODATION_BASE_URL", "http://localhost:8083"),
                resolve("booking.base-url", "BOOKING_BASE_URL", "http://localhost:8081"),
                resolve("finance.base-url", "FINANCE_BASE_URL", "http://localhost:8082"),
                resolve("maintenance.base-url", "MAINTENANCE_BASE_URL", "http://localhost:8084"),
                resolve("admin.api-key", "ADMIN_API_KEY", "ADMIN-KEY-123"),
                resolve("guide.api-key", "GUIDE_API_KEY", "GUIDE-KEY-123"),
                resolve("guest.api-key", "GUEST_API_KEY", "GUEST-KEY-123"),
                resolveBoolean("live.test.enable.rate-limit", "LIVE_TEST_ENABLE_RATE_LIMIT", false),
                resolveBoolean("live.test.enable.failure-scenarios", "LIVE_TEST_ENABLE_FAILURE_SCENARIOS", false)
        );
    }

    private static String resolve(String systemProperty, String envVar, String defaultValue) {
        String value = System.getProperty(systemProperty);
        if (value == null || value.isBlank()) {
            value = System.getenv(envVar);
        }
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return value.trim();
    }

    private static boolean resolveBoolean(String systemProperty, String envVar, boolean defaultValue) {
        String value = System.getProperty(systemProperty);
        if (value == null || value.isBlank()) {
            value = System.getenv(envVar);
        }
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return Boolean.parseBoolean(value.trim());
    }
}