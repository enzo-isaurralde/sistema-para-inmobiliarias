package com.inmobiliaria.real_estate_system.dto.response;

import java.time.LocalDateTime;

/**
 * Representación pública de un usuario (sin password).
 */
public record UserResponse(
        Long id,
        String username,
        String email,
        String role,
        Boolean enabled,
        LocalDateTime createdAt
) {
}