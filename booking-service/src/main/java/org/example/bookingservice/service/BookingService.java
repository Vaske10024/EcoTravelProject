package org.example.bookingservice.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.bookingservice.dto.request.AddOnItemRequest;
import org.example.bookingservice.dto.request.BookingCreateRequest;
import org.example.bookingservice.dto.request.BookingStatusUpdateRequest;
import org.example.bookingservice.dto.request.BookingUpdateRequest;
import org.example.bookingservice.dto.response.*;
import org.example.bookingservice.entity.*;
import org.example.bookingservice.enums.BookingStatus;
import org.example.bookingservice.exception.BusinessException;
import org.example.bookingservice.exception.ExternalServiceUnavailableException;
import org.example.bookingservice.exception.ResourceNotFoundException;
import org.example.bookingservice.repository.BookingRepository;
import org.example.bookingservice.repository.BookingStatusLogRepository;
import org.example.bookingservice.service.integration.AccommodationIntegrationFacade;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.example.bookingservice.dto.response.InternalBookingExistsResponse;
import org.example.bookingservice.dto.response.InternalBookingFinancialDetailsResponse;
import org.example.bookingservice.dto.response.InternalBookingSummaryResponse;
@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final BookingStatusLogRepository bookingStatusLogRepository;
    private final GuestService guestService;
    private final CancellationPolicyService cancellationPolicyService;
    private final AccommodationIntegrationFacade accommodationIntegrationFacade;

    @Transactional
    public BookingResponse create(BookingCreateRequest request) {
        validateDateRange(request.getStartDate(), request.getEndDate());

        RemotePricePreviewResponse preview = resolveRemotePricePreview(
                request.getUnitId(),
                request.getStartDate(),
                request.getEndDate()
        );

        ensureUnitIsAvailable(request.getUnitId(), request.getStartDate(), request.getEndDate(), null);

        Guest guest = guestService.findEntity(request.getGuestId());
        CancellationPolicy policy = cancellationPolicyService.findEntity(request.getCancellationPolicyId());

        Booking booking = Booking.builder()
                .unitId(request.getUnitId())
                .guest(guest)
                .cancellationPolicy(policy)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .totalPrice(calculateTotalPrice(preview.total(), request.getAddOnItems()))
                .status(BookingStatus.PENDING)
                .build();

        attachAddOns(booking, request.getAddOnItems());

        Booking savedBooking = bookingRepository.save(booking);
        saveStatusLog(savedBooking, null, BookingStatus.PENDING);

        return mapToResponse(savedBooking);
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getAll(Long guestId, Long unitId, BookingStatus status) {
        return bookingRepository.findAllByFilters(guestId, unitId, status)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public BookingResponse getById(Long id) {
        return mapToResponse(findEntity(id));
    }



    @Transactional(readOnly = true)
    public InternalBookingSummaryResponse getInternalSummary(Long id) {
        Booking booking = findEntity(id);
        Guest guest = booking.getGuest();

        return InternalBookingSummaryResponse.builder()
                .bookingId(booking.getId())
                .guestId(guest.getId())
                .guestFullName(guest.getFirstName() + " " + guest.getLastName())
                .unitId(booking.getUnitId())
                .status(booking.getStatus().name())
                .serviceAvailable(true)
                .message("Booking uspesno procitan.")
                .build();
    }

    @Transactional(readOnly = true)
    public InternalBookingFinancialDetailsResponse getFinancialDetails(Long id) {
        Booking booking = findEntity(id);
        Guest guest = booking.getGuest();

        return InternalBookingFinancialDetailsResponse.builder()
                .bookingId(booking.getId())
                .guestId(guest.getId())
                .unitId(booking.getUnitId())
                .startDate(booking.getStartDate())
                .endDate(booking.getEndDate())
                .totalPrice(booking.getTotalPrice())
                .status(booking.getStatus().name())
                .serviceAvailable(true)
                .message("Finansijski detalji rezervacije su uspesno procitani.")
                .build();
    }

    @Transactional(readOnly = true)
    public InternalBookingExistsResponse existsById(Long id) {
        boolean exists = bookingRepository.existsById(id);

        return InternalBookingExistsResponse.builder()
                .bookingId(id)
                .exists(exists)
                .serviceAvailable(true)
                .message(exists ? "Booking postoji." : "Booking ne postoji.")
                .build();
    }


    @Transactional
    public BookingResponse update(Long id, BookingUpdateRequest request) {
        validateDateRange(request.getStartDate(), request.getEndDate());

        Booking booking = findEntity(id);
        ensureBookingMutable(booking);

        RemotePricePreviewResponse preview = resolveRemotePricePreview(
                request.getUnitId(),
                request.getStartDate(),
                request.getEndDate()
        );

        ensureUnitIsAvailable(request.getUnitId(), request.getStartDate(), request.getEndDate(), id);

        Guest guest = guestService.findEntity(request.getGuestId());
        CancellationPolicy policy = cancellationPolicyService.findEntity(request.getCancellationPolicyId());

        booking.setUnitId(request.getUnitId());
        booking.setGuest(guest);
        booking.setCancellationPolicy(policy);
        booking.setStartDate(request.getStartDate());
        booking.setEndDate(request.getEndDate());
        booking.setTotalPrice(calculateTotalPrice(preview.total(), request.getAddOnItems()));

        booking.getAddOnItems().clear();
        attachAddOns(booking, request.getAddOnItems());

        return mapToResponse(bookingRepository.save(booking));
    }

    @Transactional
    public BookingResponse updateStatus(Long id, BookingStatusUpdateRequest request) {
        Booking booking = findEntity(id);
        BookingStatus oldStatus = booking.getStatus();

        if (oldStatus == request.getStatus()) {
            throw new BusinessException("Booking vec ima trazeni status.");
        }

        validateStatusTransition(oldStatus, request.getStatus());

        booking.setStatus(request.getStatus());
        Booking updatedBooking = bookingRepository.save(booking);
        saveStatusLog(updatedBooking, oldStatus, request.getStatus());

        return mapToResponse(updatedBooking);
    }


    private RemotePricePreviewResponse resolveRemotePricePreview(Long unitId,
                                                                 LocalDate startDate,
                                                                 LocalDate endDate) {
        RemoteUnitSummaryResponse summary = accommodationIntegrationFacade.getUnitSummary(unitId);
        if (summary.fallback()) {
            throw new ExternalServiceUnavailableException(summary.message());
        }
        if (!summary.exists()) {
            throw new ResourceNotFoundException("Unit sa ID " + unitId + " nije pronađen.");
        }

        RemoteAvailabilityResponse availability =
                accommodationIntegrationFacade.checkAvailability(unitId, startDate, endDate);

        if (availability.fallback()) {
            throw new ExternalServiceUnavailableException(availability.message());
        }
        if (!availability.available()) {
            throw new BusinessException("Jedinica nije dostupna u traženom periodu.");
        }

        RemotePricePreviewResponse preview =
                accommodationIntegrationFacade.getPricePreview(unitId, startDate, endDate);

        if (preview.fallback()) {
            throw new ExternalServiceUnavailableException(preview.message());
        }

        return preview;
    }

    private void ensureBookingMutable(Booking booking) {
        if (booking.getStatus() == BookingStatus.CANCELLED
                || booking.getStatus() == BookingStatus.COMPLETED) {
            throw new BusinessException(
                    "Booking sa statusom " + booking.getStatus() + " nije dozvoljeno menjati."
            );
        }
    }

    private void validateStatusTransition(BookingStatus oldStatus, BookingStatus newStatus) {
        switch (oldStatus) {
            case PENDING -> {
                if (newStatus != BookingStatus.CONFIRMED && newStatus != BookingStatus.CANCELLED) {
                    throw new BusinessException("Dozvoljeni prelazi iz PENDING su samo CONFIRMED ili CANCELLED.");
                }
            }
            case CONFIRMED -> {
                if (newStatus != BookingStatus.COMPLETED && newStatus != BookingStatus.CANCELLED) {
                    throw new BusinessException("Dozvoljeni prelazi iz CONFIRMED su samo COMPLETED ili CANCELLED.");
                }
            }
            case CANCELLED, COMPLETED ->
                    throw new BusinessException("Nije dozvoljena promena statusa iz terminalnog stanja " + oldStatus + ".");
        }
    }
    @Transactional
    public void delete(Long id) {
        Booking booking = findEntity(id);

        if (booking.getStatus() != BookingStatus.PENDING && booking.getStatus() != BookingStatus.CANCELLED) {
            throw new BusinessException("Fizicko brisanje je dozvoljeno samo za booking sa statusom PENDING ili CANCELLED.");
        }

        bookingRepository.delete(booking);
    }


    @Transactional(readOnly = true)
    public Booking findEntity(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking sa ID " + id + " nije pronadjen."));
    }

    private void validateDateRange(java.time.LocalDate startDate, java.time.LocalDate endDate) {
        if (!endDate.isAfter(startDate)) {
            throw new BusinessException("Datum kraja mora biti posle datuma pocetka.");
        }
    }

    private void ensureUnitIsAvailable(Long unitId, java.time.LocalDate startDate, java.time.LocalDate endDate, Long excludeBookingId) {
        boolean overlappingExists = bookingRepository.existsOverlappingBooking(unitId, startDate, endDate, excludeBookingId);
        if (overlappingExists) {
            throw new BusinessException("Unit je vec rezervisan u trazenom periodu.");
        }
    }

    private BigDecimal calculateTotalPrice(BigDecimal accommodationTotal,
                                           List<AddOnItemRequest> addOnItems) {
        BigDecimal addOnsTotal = addOnItems.stream()
                .map(AddOnItemRequest::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return accommodationTotal.add(addOnsTotal).setScale(2, RoundingMode.HALF_UP);
    }

    private void attachAddOns(Booking booking, List<AddOnItemRequest> requests) {
        for (AddOnItemRequest request : requests) {
            AddOnItem item = AddOnItem.builder()
                    .booking(booking)
                    .serviceName(request.getServiceName().trim())
                    .price(request.getPrice().setScale(2, RoundingMode.HALF_UP))
                    .build();

            booking.getAddOnItems().add(item);
        }
    }

    private void saveStatusLog(Booking booking, BookingStatus oldStatus, BookingStatus newStatus) {
        BookingStatusLog log = BookingStatusLog.builder()
                .booking(booking)
                .oldStatus(oldStatus == null ? null : oldStatus.name())
                .newStatus(newStatus.name())
                .changedAt(LocalDateTime.now())
                .build();

        bookingStatusLogRepository.save(log);
    }

    private BookingResponse mapToResponse(Booking booking) {
        Guest guest = booking.getGuest();
        CancellationPolicy policy = booking.getCancellationPolicy();

        GuestResponse guestResponse = GuestResponse.builder()
                .id(guest.getId())
                .firstName(guest.getFirstName())
                .lastName(guest.getLastName())
                .email(guest.getEmail())
                .phoneNumber(guest.getPhoneNumber())
                .build();

        CancellationPolicyResponse policyResponse = CancellationPolicyResponse.builder()
                .id(policy.getId())
                .policyName(policy.getPolicyName())
                .refundPercentage(policy.getRefundPercentage())
                .build();

        List<AddOnItemResponse> addOnItemResponses = booking.getAddOnItems().stream()
                .sorted(Comparator.comparing(AddOnItem::getId, Comparator.nullsLast(Long::compareTo)))
                .map(item -> AddOnItemResponse.builder()
                        .id(item.getId())
                        .serviceName(item.getServiceName())
                        .price(item.getPrice())
                        .build())
                .toList();

        List<BookingStatusLogResponse> logResponses = bookingStatusLogRepository.findByBookingIdOrderByChangedAtDesc(booking.getId())
                .stream()
                .map(log -> BookingStatusLogResponse.builder()
                        .id(log.getId())
                        .oldStatus(log.getOldStatus())
                        .newStatus(log.getNewStatus())
                        .changedAt(log.getChangedAt())
                        .build())
                .toList();

        long nights = ChronoUnit.DAYS.between(booking.getStartDate(), booking.getEndDate());

        return BookingResponse.builder()
                .id(booking.getId())
                .unitId(booking.getUnitId())
                .guest(guestResponse)
                .cancellationPolicy(policyResponse)
                .startDate(booking.getStartDate())
                .endDate(booking.getEndDate())
                .numberOfNights(nights)
                .totalPrice(booking.getTotalPrice())
                .status(booking.getStatus())
                .addOnItems(addOnItemResponses)
                .statusLogs(logResponses)
                .build();
    }
}
