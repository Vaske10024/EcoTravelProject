package org.example.bookingservice.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class BookingStatusLogResponse {

    private Long id;
    private String oldStatus;
    private String newStatus;
    private LocalDateTime changedAt;
}
