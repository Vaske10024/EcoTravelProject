package com.ecotravel.accommodation.exception;

import java.time.LocalDateTime;
import java.util.Map;

public record ApiErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String traceId,
        Map<String, String> validationErrors
) {
}