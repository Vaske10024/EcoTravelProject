package org.example.bookingservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.bookingservice.dto.request.CancellationPolicyRequest;
import org.example.bookingservice.dto.response.CancellationPolicyResponse;
import org.example.bookingservice.service.CancellationPolicyService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cancellation-policies")
@RequiredArgsConstructor
@Tag(name = "Cancellation Policies", description = "Operacije nad politikama otkazivanja")
public class CancellationPolicyController {

    private final CancellationPolicyService cancellationPolicyService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Kreiranje nove politike otkazivanja")
    public CancellationPolicyResponse create(@Valid @RequestBody CancellationPolicyRequest request) {
        return cancellationPolicyService.create(request);
    }

    @GetMapping
    @Operation(summary = "Prikaz svih politika otkazivanja")
    public List<CancellationPolicyResponse> getAll() {
        return cancellationPolicyService.getAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Prikaz politike otkazivanja po ID-u")
    public CancellationPolicyResponse getById(@PathVariable Long id) {
        return cancellationPolicyService.getById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Izmena politike otkazivanja")
    public CancellationPolicyResponse update(@PathVariable Long id,
                                             @Valid @RequestBody CancellationPolicyRequest request) {
        return cancellationPolicyService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Brisanje politike otkazivanja")
    public void delete(@PathVariable Long id) {
        cancellationPolicyService.delete(id);
    }

}
