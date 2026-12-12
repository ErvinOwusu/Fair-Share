package com.fairshare.households;

import java.util.Arrays;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Allows configured frontend origins to call the API.
 */
@Configuration
public class ApiCorsConfiguration implements WebMvcConfigurer {

    private static final String ALLOWED_ORIGINS_PROPERTY =
            "${app.allowed-origins:http://localhost:3000,"
            + "http://localhost:5173}";

    private final String[] allowedOrigins;

    public ApiCorsConfiguration(
            @Value(ALLOWED_ORIGINS_PROPERTY) String allowedOrigins) {
        this.allowedOrigins = Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(origin -> !origin.isEmpty())
                .toArray(String[]::new);
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(allowedOrigins)
                .allowedMethods("GET", "POST", "PATCH", "OPTIONS")
                .allowedHeaders("Authorization", "Content-Type");
    }
}
