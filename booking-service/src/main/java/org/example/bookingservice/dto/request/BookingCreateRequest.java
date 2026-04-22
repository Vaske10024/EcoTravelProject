package org.example.bookingservice.dto.request;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class BookingCreateRequest {

    @Schema(example = "101")
    @NotNull(message = "Unit ID je obavezan.")
    private Long unitId;

    @Schema(example = "1")
    @NotNull(message = "Guest ID je obavezan.")
    private Long guestId;

    @Schema(example = "1")
    @NotNull(message = "Cancellation policy ID je obavezan.")
    private Long cancellationPolicyId;

    @Schema(example = "2026-07-10")
    @NotNull(message = "Datum pocetka je obavezan.")
    @FutureOrPresent(message = "Datum pocetka ne moze biti u proslosti.")
    private LocalDate startDate;

    @Schema(example = "2026-07-14")
    @NotNull(message = "Datum kraja je obavezan.")
    @Future(message = "Datum kraja mora biti u buducnosti.")
    private LocalDate endDate;

    @Schema(example = "95.00", description = "Snapshot cene po nocenju preuzet iz Unit servisa.")
    @NotNull(message = "Cena po nocenju je obavezna.")
    @DecimalMin(value = "0.00", inclusive = false, message = "Cena po nocenju mora biti veca od 0.")
    private BigDecimal pricePerNight;

    @Valid
    @NotNull(message = "Lista dodatnih usluga je obavezna. Ako nema dodatnih usluga, posalji praznu listu.")
    private List<AddOnItemRequest> addOnItems;
}