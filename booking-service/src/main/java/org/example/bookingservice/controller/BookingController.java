package org.example.bookingservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.bookingservice.dto.request.BookingCreateRequest;
import org.example.bookingservice.dto.request.BookingStatusUpdateRequest;
import org.example.bookingservice.dto.request.BookingUpdateRequest;
import org.example.bookingservice.dto.response.BookingResponse;
import org.example.bookingservice.enums.BookingStatus;
import org.example.bookingservice.service.BookingService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@Tag(name = "Bookings", description = "Operacije nad rezervacijama")
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Kreiranje rezervacije", description = "Izracunava ukupan iznos i automatski upisuje status log.")
    public BookingResponse create(@Valid @RequestBody BookingCreateRequest request) {
        return bookingService.create(request);
    }

    @GetMapping
    @Operation(summary = "Filtriran prikaz rezervacija")
    public List<BookingResponse> getAll(@RequestParam(required = false) Long guestId,
                                        @RequestParam(required = false) Long unitId,
                                        @RequestParam(required = false) BookingStatus status) {
        return bookingService.getAll(guestId, unitId, status);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Prikaz rezervacije po ID-u")
    public BookingResponse getById(@PathVariable Long id) {
        return bookingService.getById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Izmena kompletne rezervacije", description = "Ponovo racuna ukupan iznos nakon izmene datuma ili dodatnih usluga.")
    public BookingResponse update(@PathVariable Long id, @Valid @RequestBody BookingUpdateRequest request) {
        return bookingService.update(id, request);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Promena statusa rezervacije", description = "Svaka promena statusa se upisuje u booking_status_logs.")
    public BookingResponse updateStatus(@PathVariable Long id, @Valid @RequestBody BookingStatusUpdateRequest request) {
        return bookingService.updateStatus(id, request);
    }


    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Brisanje rezervacije")
    public void delete(@PathVariable Long id) {
        bookingService.delete(id);
    }


}
