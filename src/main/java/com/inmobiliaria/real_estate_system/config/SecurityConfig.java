package com.inmobiliaria.real_estate_system.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuración de seguridad.
 * Estado actual: endpoints públicos para registro/login, el resto protegido
 * por JWT (se completa en 3.2).
 *
 * <p>Se habilita {@code @EnableMethodSecurity} para usar {@code @PreAuthorize}
 * en los controllers de admin (etapa 3.3).</p>
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    /**
     * BCrypt para hashear contraseñas.
     * Se usa el bean en {@code UserService} al registrar.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Cadena de filtros.
     * Por ahora: CORS habilitado, CSRF deshabilitado (API REST sin estado),
     * sesiones STATELESS, todo permitido hasta que el JWT esté completo.
     * En 3.2 se restringe /api/admin/** a ADMIN.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> {})
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll()  // temporal: se restringe en 3.2
                );
        return http.build();
    }
}