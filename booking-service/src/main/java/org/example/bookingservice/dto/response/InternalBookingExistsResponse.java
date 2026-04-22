package org.example.bookingservice.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class InternalBookingExistsResponse {
    private Long bookingId;
    private boolean exists;
    private boolean serviceAvailable;
    private String message;
}