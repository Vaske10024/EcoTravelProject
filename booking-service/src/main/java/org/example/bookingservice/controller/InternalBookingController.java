package org.example.bookingservice.controller;

import lombok.RequiredArgsConstructor;
import org.example.bookingservice.dto.response.InternalBookingExistsResponse;
import org.example.bookingservice.dto.response.InternalBookingFinancialDetailsResponse;
import org.example.bookingservice.dto.response.InternalBookingSummaryResponse;
import org.example.bookingservice.service.BookingService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/internal/bookings")
@RequiredArgsConstructor
public class InternalBookingController {

    private final BookingService bookingService;

    @GetMapping("/{id}/summary")
    public InternalBookingSummaryResponse getSummary(@PathVariable Long id) {
        return bookingService.getInternalSummary(id);
    }

    @GetMapping("/{id}/financial-details")
    public InternalBookingFinancialDetailsResponse getFinancialDetails(@PathVariable Long id) {
        return bookingService.getFinancialDetails(id);
    }

    @GetMapping("/{id}/exists")
    public InternalBookingExistsResponse exists(@PathVariable Long id) {
        return bookingService.existsById(id);
    }
}