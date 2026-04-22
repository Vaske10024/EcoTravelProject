package org.example.authservice.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class AuthValidationResponse {
    private boolean authenticated;
    private Long userId;
    private String username;
    private List<String> roles;
    private String message;
}