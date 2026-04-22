package org.example.financeservice.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class RemoteBookingExistsResponse {
    private Long bookingId;
    private boolean exists;
    private boolean serviceAvailable;
    private String message;
}