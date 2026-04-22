package org.example.gatewayservice.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class AuthValidationResponse {
    private boolean authenticated;
    private Long userId;
    private String username;
    private List<String> roles;
    private String message;
}