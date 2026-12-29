package com.inmobiliaria.real_estate_system.dto.response;

import java.math.BigDecimal;

/**
 * Versión liviana de una unidad funcional para listados paginados del portal.
 * No incluye descripción ni listas de imágenes/citas.
 */
public record HouseSummaryResponse(
        Long id,
        String unitLabel,
        String type,
        BigDecimal areaTotal,
        BigDecimal totalPrice,
        String currency,
        BigDecimal expenses,
        Integer bedrooms,
        Integer fullBathrooms,
        Boolean published,
        String buildingName,
        String brandName,
        String region
) {
}