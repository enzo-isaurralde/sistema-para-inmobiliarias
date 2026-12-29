package com.inmobiliaria.real_estate_system.dto.response;

import java.time.LocalDateTime;

/**
 * Representación de una torre/cuerpo para respuestas de la API.
 */
public record BuildingResponse(
        Long id,
        Long brandId,
        String brandName,
        String name,
        Integer totalFloors,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}