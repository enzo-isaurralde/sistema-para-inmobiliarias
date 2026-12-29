package com.inmobiliaria.real_estate_system.dto.response;

/**
 * Respuesta de login/registro: JWT + usuario.
 */
public record AuthResponse(String token, UserResponse user) {
}