package org.example.authservice.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class AuthUserResponse {
    private Long userId;
    private String username;
    private boolean enabled;
    private List<String> roles;
}