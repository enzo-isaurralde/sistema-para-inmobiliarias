package com.inmobiliaria.real_estate_system.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Representación de un emprendimiento/edificio para respuestas de la API.
 */
public record BrandResponse(
        Long id,
        String name,
        String region,
        String address,
        BigDecimal averagePrice,
        String coverImage,
        String status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}