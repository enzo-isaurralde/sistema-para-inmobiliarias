package com.inmobiliaria.real_estate_system.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Representación completa de una unidad funcional para el detalle
 * del portal o del panel admin.
 */
public record HouseResponse(
        Long id,
        Long buildingId,
        String buildingName,
        Long brandId,
        String brandName,
        String region,
        String address,
        String unitLabel,
        String type,
        BigDecimal areaCovered,
        BigDecimal areaTotal,
        BigDecimal totalPrice,
        String currency,
        BigDecimal expenses,
        String orientation,
        Integer floor,
        Integer bedrooms,
        Integer fullBathrooms,
        Integer parkingLots,
        Integer storageUnits,
        Boolean furnished,
        Boolean petsAllowed,
        String description,
        Boolean published,
        List<HouseImageResponse> images,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    /**
     * Representación mínima de una imagen dentro del detalle de una unidad.
     */
    public record HouseImageResponse(Long id, String objectName, Integer sortOrder) {
    }
}