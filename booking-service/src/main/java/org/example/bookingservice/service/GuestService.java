package org.example.bookingservice.service;

import lombok.RequiredArgsConstructor;
import org.example.bookingservice.dto.request.GuestRequest;
import org.example.bookingservice.dto.response.GuestResponse;
import org.example.bookingservice.entity.Guest;
import org.example.bookingservice.exception.BusinessException;
import org.example.bookingservice.exception.ResourceNotFoundException;
import org.example.bookingservice.repository.BookingRepository;
import org.example.bookingservice.repository.GuestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GuestService {

    private final GuestRepository guestRepository;
    private final BookingRepository bookingRepository;

    @Transactional
    public GuestResponse create(GuestRequest request) {
        String normalizedEmail = normalizeEmail(request.getEmail());

        if (guestRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new BusinessException("Gost sa prosledjenim email-om vec postoji.");
        }

        Guest guest = Guest.builder()
                .firstName(normalizeText(request.getFirstName()))
                .lastName(normalizeText(request.getLastName()))
                .email(normalizedEmail)
                .phoneNumber(normalizePhone(request.getPhoneNumber()))
                .build();

        return toResponse(guestRepository.save(guest));
    }

    @Transactional(readOnly = true)
    public List<GuestResponse> getAll() {
        return guestRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public GuestResponse getById(Long id) {
        return toResponse(findEntity(id));
    }

    @Transactional
    public GuestResponse update(Long id, GuestRequest request) {
        Guest guest = findEntity(id);
        String normalizedEmail = normalizeEmail(request.getEmail());

        if (guestRepository.existsByEmailIgnoreCaseAndIdNot(normalizedEmail, id)) {
            throw new BusinessException("Drugi gost vec koristi prosledjeni email.");
        }

        guest.setFirstName(normalizeText(request.getFirstName()));
        guest.setLastName(normalizeText(request.getLastName()));
        guest.setEmail(normalizedEmail);
        guest.setPhoneNumber(normalizePhone(request.getPhoneNumber()));

        return toResponse(guestRepository.save(guest));
    }

    @Transactional
    public void delete(Long id) {
        Guest guest = findEntity(id);

        if (bookingRepository.existsByGuest_Id(id)) {
            throw new BusinessException("Gost ne moze biti obrisan jer ima povezane rezervacije.");
        }

        guestRepository.delete(guest);
    }

    @Transactional(readOnly = true)
    public Guest findEntity(Long id) {
        return guestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Gost sa ID " + id + " nije pronadjen."));
    }

    private GuestResponse toResponse(Guest guest) {
        return GuestResponse.builder()
                .id(guest.getId())
                .firstName(guest.getFirstName())
                .lastName(guest.getLastName())
                .email(guest.getEmail())
                .phoneNumber(guest.getPhoneNumber())
                .build();
    }

    private String normalizeText(String value) {
        return value.trim();
    }

    private String normalizeEmail(String value) {
        return value.trim().toLowerCase();
    }

    private String normalizePhone(String value) {
        return value.trim();
    }
}
