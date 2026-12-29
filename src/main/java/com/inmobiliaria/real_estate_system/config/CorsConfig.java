package com.inmobiliaria.real_estate_system.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuración global de CORS para permitir que el frontend
 * (Vue en desarrollo, o el dominio de producción) consuma la API.
 *
 * <p>Los orígenes se leen de {@code app.cors.allowed-origins} en
 * {@code application.properties}, separados por coma. Si no se define,
 * se permite {@code http://localhost:5173} (Vite por defecto) y
 * {@code http://localhost:3000} (otras herramientas).</p>
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Value("${app.cors.allowed-origins:http://localhost:5173,http://localhost:3000}")
    private String[] allowedOrigins;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(allowedOrigins)
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
}