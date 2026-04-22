package org.example.authservice.service;

import lombok.RequiredArgsConstructor;
import org.example.authservice.dto.response.AuthUserResponse;
import org.example.authservice.dto.response.AuthValidationResponse;
import org.example.authservice.entity.Role;
import org.example.authservice.entity.User;
import org.example.authservice.exception.ResourceNotFoundException;
import org.example.authservice.exception.UnauthorizedException;
import org.example.authservice.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public AuthValidationResponse validateByApiKey(String apiKey) {
        String normalizedApiKey = normalizeApiKey(apiKey);

        User user = userRepository.findByApiKey(normalizedApiKey)
                .orElseThrow(() -> new UnauthorizedException("Prosledjeni API kljuc nije validan."));

        if (!user.isEnabled()) {
            throw new UnauthorizedException("Korisnik je deaktiviran.");
        }

        /// response sa tima da li postoji korisnik i koja mu je rola
        return AuthValidationResponse.builder()
                .authenticated(true)
                .userId(user.getId())
                .username(user.getUsername())
                .roles(extractRoles(user))
                .message("Korisnik je uspesno validiran.")
                .build();
    }

    @Transactional(readOnly = true)
    public AuthUserResponse getByUsername(String username) {
        String normalizedUsername = normalizeUsername(username);

        User user = userRepository.findByUsernameIgnoreCase(normalizedUsername)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Korisnik sa username-om " + normalizedUsername + " nije pronadjen."
                ));

        return AuthUserResponse.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .enabled(user.isEnabled())
                .roles(extractRoles(user))
                .build();
    }

    private List<String> extractRoles(User user) {
        return user.getRoles().stream()
                .map(Role::getName)
                .map(Enum::name)
                .sorted(Comparator.naturalOrder())
                .toList();
    }

    private String normalizeApiKey(String apiKey) {
        if (!StringUtils.hasText(apiKey)) {
            throw new UnauthorizedException("X-API-KEY zaglavlje je obavezno.");
        }
        return apiKey.trim();
    }

    private String normalizeUsername(String username) {
        if (!StringUtils.hasText(username)) {
            throw new ResourceNotFoundException("Username je obavezan.");
        }
        return username.trim();
    }
}