package org.example.bookingservice.dto.response;

import lombok.Builder;
import lombok.Getter;
import org.example.bookingservice.enums.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@Builder
public class BookingResponse {

    private Long id;
    private Long unitId;
    private GuestResponse guest;
    private CancellationPolicyResponse cancellationPolicy;
    private LocalDate startDate;
    private LocalDate endDate;
    private Long numberOfNights;
    private BigDecimal totalPrice;
    private BookingStatus status;
    private List<AddOnItemResponse> addOnItems;
    private List<BookingStatusLogResponse> statusLogs;
}
