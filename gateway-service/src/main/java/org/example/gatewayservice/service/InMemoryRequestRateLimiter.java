package org.example.gatewayservice.service;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.example.gatewayservice.config.GatewayRateLimitProperties;
import org.springframework.cloud.context.environment.EnvironmentChangeEvent;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class InMemoryRequestRateLimiter {

    private final GatewayRateLimitProperties properties;
    private final ConcurrentHashMap<String, WindowCounter> counters = new ConcurrentHashMap<>();

    public RateLimitDecision evaluate(String clientIdentifier, String path, HttpMethod method) {
        return properties.findMatchingRule(path, method)
                .map(rule -> {
                    String key = clientIdentifier + "::" + rule.getPathPattern() + "::" + rule.getMethods();
                    WindowCounter counter = counters.computeIfAbsent(key, ignored -> new WindowCounter());
                    return counter.tryAcquire(rule.getMaxRequests(), rule.getWindowSeconds());
                })
                .orElseGet(() -> new RateLimitDecision(true, 0));
    }

    @EventListener(EnvironmentChangeEvent.class)
    public void clearCountersOnEnvironmentChange() {
        counters.clear();
    }

    @Getter
    @AllArgsConstructor
    public static class RateLimitDecision {

        private boolean allowed;
        private long retryAfterSeconds;
    }

    private static final class WindowCounter {

        private long windowStartMillis = System.currentTimeMillis();
        private int requestCount = 0;

        synchronized RateLimitDecision tryAcquire(int maxRequests, long windowSeconds) {
            long now = System.currentTimeMillis();
            long windowMillis = windowSeconds * 1000L;

            if (now - windowStartMillis >= windowMillis) {
                windowStartMillis = now;
                requestCount = 0;
            }

            if (requestCount >= maxRequests) {
                long retryAfterMillis = windowMillis - (now - windowStartMillis);
                long retryAfterSeconds = Math.max(1, (long) Math.ceil(retryAfterMillis / 1000.0));
                return new RateLimitDecision(false, retryAfterSeconds);
            }

            requestCount++;
            return new RateLimitDecision(true, 0);
        }
    }
}