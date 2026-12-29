package com.inmobiliaria.real_estate_system.dto.response;

import java.time.LocalDateTime;

/**
 * Representación de una cita de visita.
 */
public record AppointmentResponse(
        Long id,
        Long userId,
        String username,
        Long houseId,
        String houseUnitLabel,
        String houseType,
        String brandName,
        String region,
        LocalDateTime scheduledAt,
        String status,
        String notes,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}