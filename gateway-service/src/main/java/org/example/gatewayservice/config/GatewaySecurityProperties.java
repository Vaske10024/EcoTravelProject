package org.example.gatewayservice.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.http.HttpMethod;
import org.springframework.util.AntPathMatcher;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Getter
@Setter
@RefreshScope
@ConfigurationProperties(prefix = "gateway.security")
public class GatewaySecurityProperties {

    private final AntPathMatcher pathMatcher = new AntPathMatcher();
    private List<RouteRule> rules = new ArrayList<>();

    public Optional<RouteRule> findMatchingRule(String path, HttpMethod method) {
        return rules.stream()
                .filter(rule -> rule.matches(path, method, pathMatcher))
                .findFirst();
    }

    @Getter
    @Setter
    public static class RouteRule {

        private String pathPattern;
        private List<String> methods = new ArrayList<>();
        private List<String> requiredRoles = new ArrayList<>();
        private boolean publicRoute;

        boolean matches(String path, HttpMethod method, AntPathMatcher matcher) {
            if (pathPattern == null || !matcher.match(pathPattern, path)) {
                return false;
            }
            if (methods == null || methods.isEmpty()) {
                return true;
            }
            if (method == null) {
                return false;
            }
            return methods.stream()
                    .map(value -> value.toUpperCase(Locale.ROOT))
                    .anyMatch(value -> value.equals(method.name()));
        }
    }
}