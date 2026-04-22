package com.ecotravel.accommodation.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI accommodationOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Accommodation Service API")
                .version("1.0")
                .description("API za upravljanje smeštajem, sadržajima, cenama i dostupnošću."));
    }
}
