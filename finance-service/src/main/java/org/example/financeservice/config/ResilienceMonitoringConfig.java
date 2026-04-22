package org.example.financeservice.config;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.core.registry.EntryAddedEvent;
import io.github.resilience4j.core.registry.EntryRemovedEvent;
import io.github.resilience4j.core.registry.EntryReplacedEvent;
import io.github.resilience4j.core.registry.RegistryEventConsumer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class ResilienceMonitoringConfig {


    @Bean

    public RegistryEventConsumer<CircuitBreaker> customCircuitBreakerRegistryEventConsumer() {
        return new RegistryEventConsumer<>() {
            @Override
            public void onEntryAddedEvent(EntryAddedEvent<CircuitBreaker> event) {
                CircuitBreaker circuitBreaker = event.getAddedEntry();

                circuitBreaker.getEventPublisher()
                        .onStateTransition(e ->
                                log.warn("CircuitBreaker [{}] transition: {}",
                                        circuitBreaker.getName(),
                                        e.getStateTransition()))
                        .onError(e ->
                                log.error("CircuitBreaker [{}] error: {}",
                                        circuitBreaker.getName(),
                                        e.getThrowable().getMessage()))
                        .onCallNotPermitted(e ->
                                log.error("CircuitBreaker [{}] blokirao je poziv jer je OPEN/HALF_OPEN.",
                                        circuitBreaker.getName()));
            }

            @Override
            public void onEntryRemovedEvent(EntryRemovedEvent<CircuitBreaker> event) {
            }

            @Override
            public void onEntryReplacedEvent(EntryReplacedEvent<CircuitBreaker> event) {
            }
        };
    }
}