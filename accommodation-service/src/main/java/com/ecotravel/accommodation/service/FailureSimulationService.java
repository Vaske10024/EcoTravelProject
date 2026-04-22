package com.ecotravel.accommodation.service;

import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class FailureSimulationService {

    private final AtomicBoolean failureModeEnabled = new AtomicBoolean(false);

    public boolean setFailureMode(boolean enabled) {
        failureModeEnabled.set(enabled);
        return failureModeEnabled.get();
    }

    public boolean isFailureModeEnabled() {
        return failureModeEnabled.get();
    }

    public void throwIfFailureModeEnabled() {
        if (failureModeEnabled.get()) {
            throw new IllegalStateException("Simulirani kvar accommodation-service mikroservisa.");
        }
    }
}
