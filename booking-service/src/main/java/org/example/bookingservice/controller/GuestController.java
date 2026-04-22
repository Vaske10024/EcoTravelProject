package org.example.bookingservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.bookingservice.dto.request.GuestRequest;
import org.example.bookingservice.dto.response.GuestResponse;
import org.example.bookingservice.service.GuestService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/guests")
@RequiredArgsConstructor
@Tag(name = "Guests", description = "Operacije nad gostima")
public class GuestController {

    private final GuestService guestService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Kreiranje novog gosta")
    public GuestResponse create(@Valid @RequestBody GuestRequest request) {
        return guestService.create(request);
    }

    @GetMapping
    @Operation(summary = "Prikaz svih gostiju")
    public List<GuestResponse> getAll() {
        return guestService.getAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Prikaz jednog gosta po ID-u")
    public GuestResponse getById(@PathVariable Long id) {
        return guestService.getById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Izmena gosta")
    public GuestResponse update(@PathVariable Long id, @Valid @RequestBody GuestRequest request) {
        return guestService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Brisanje gosta")
    public void delete(@PathVariable Long id) {
        guestService.delete(id);
    }

}
