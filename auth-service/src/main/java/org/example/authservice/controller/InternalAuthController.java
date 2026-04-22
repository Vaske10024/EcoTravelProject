package org.example.authservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.authservice.dto.response.AuthUserResponse;
import org.example.authservice.dto.response.AuthValidationResponse;
import org.example.authservice.service.AuthService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/internal/auth")
@RequiredArgsConstructor
@Tag(name = "Internal Auth", description = "Interne operacije za validaciju identiteta")
public class InternalAuthController {

    private final AuthService authService;

    @GetMapping("/validate")
    @Operation(summary = "Validacija korisnika po X-API-KEY zaglavlju")
    public AuthValidationResponse validate(@RequestHeader("X-API-KEY") String apiKey) {
        return authService.validateByApiKey(apiKey);
    }

    @GetMapping("/users/{username}")
    @Operation(summary = "Interni pregled korisnika po username-u")
    public AuthUserResponse getByUsername(@PathVariable String username) {
        return authService.getByUsername(username);
    }
}