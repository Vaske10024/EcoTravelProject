package org.example.authservice;

import jakarta.transaction.Transactional;
import org.example.authservice.entity.User;
import org.example.authservice.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AuthServiceIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired UserRepository userRepository;

    @Test
    void shouldValidateUserByApiKey() throws Exception {
        mockMvc.perform(get("/api/internal/auth/validate")
                        .header("X-API-KEY", "ADMIN-KEY-123")
                        .header("X-Trace-Id", "trace-auth-1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Trace-Id", "trace-auth-1"))
                .andExpect(jsonPath("$.authenticated").value(true))
                .andExpect(jsonPath("$.username").value("admin"))
                .andExpect(jsonPath("$.roles[0]").value("ADMIN"));
    }

    @Test
    void shouldRejectBlankApiKey() throws Exception {
        mockMvc.perform(get("/api/internal/auth/validate")
                        .header("X-API-KEY", "   "))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value(containsString("obavezno")));
    }

    @Test
    void shouldRejectInvalidApiKey() throws Exception {
        mockMvc.perform(get("/api/internal/auth/validate")
                        .header("X-API-KEY", "NOT-VALID"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value(containsString("nije validan")));
    }

    @Test
    void shouldRejectDisabledUser() throws Exception {
        User guest = userRepository.findByUsernameIgnoreCase("guest").orElseThrow();
        guest.setEnabled(false);
        userRepository.save(guest);

        mockMvc.perform(get("/api/internal/auth/validate")
                        .header("X-API-KEY", "GUEST-KEY-123"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value(containsString("deaktiviran")));
    }

    @Test
    void shouldGetUserByUsernameIgnoringCase() throws Exception {
        mockMvc.perform(get("/api/internal/auth/users/{username}", "ADMIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("admin"))
                .andExpect(jsonPath("$.enabled").value(true))
                .andExpect(jsonPath("$.roles[0]").value("ADMIN"));
    }

    @Test
    void shouldReturn404ForUnknownUsername() throws Exception {
        mockMvc.perform(get("/api/internal/auth/users/{username}", "nobody"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(containsString("nije pronadjen")));
    }
}