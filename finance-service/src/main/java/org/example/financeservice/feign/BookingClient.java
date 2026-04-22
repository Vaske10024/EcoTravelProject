package org.example.financeservice.feign;

import org.example.financeservice.client.BookingClientFeignConfig;
import org.example.financeservice.dto.response.RemoteBookingExistsResponse;
import org.example.financeservice.dto.response.RemoteBookingFinancialDetailsResponse;
import org.example.financeservice.dto.response.RemoteBookingSummaryResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        name = "bookingServiceClient",
        url = "${clients.booking-service.url}",
        configuration = BookingClientFeignConfig.class
)
public interface BookingClient {

    @GetMapping("/api/internal/bookings/{id}/summary")
    RemoteBookingSummaryResponse getBookingSummary(@PathVariable("id") Long id);

    @GetMapping("/api/internal/bookings/{id}/financial-details")
    RemoteBookingFinancialDetailsResponse getBookingFinancialDetails(@PathVariable("id") Long id);

    @GetMapping("/api/internal/bookings/{id}/exists")
    RemoteBookingExistsResponse existsBooking(@PathVariable("id") Long id);
}