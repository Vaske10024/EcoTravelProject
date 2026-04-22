package org.example.bookingservice.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.example.bookingservice.enums.BookingStatus;

@Getter
@Setter
public class BookingStatusUpdateRequest {

    @Schema(example = "CONFIRMED")
    @NotNull(message = "Novi status je obavezan.")
    private BookingStatus status;
}
