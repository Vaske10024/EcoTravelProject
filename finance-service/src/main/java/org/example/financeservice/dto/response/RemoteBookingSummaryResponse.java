package org.example.financeservice.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class RemoteBookingSummaryResponse {
    private Long bookingId;
    private Long guestId;
    private String guestFullName;
    private Long unitId;
    private String status;
    private boolean serviceAvailable;
    private String message;
}