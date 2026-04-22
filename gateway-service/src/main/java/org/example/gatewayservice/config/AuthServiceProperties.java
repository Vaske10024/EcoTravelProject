package org.example.gatewayservice.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;

@Getter
@Setter
@RefreshScope
@ConfigurationProperties(prefix = "clients.auth-service")
public class AuthServiceProperties {

    private String baseUrl;
    private String validatePath = "/api/internal/auth/validate";
    private int connectTimeoutMillis = 3000;
    private int readTimeoutMillis = 3000;
}