package com.inmobiliaria.real_estate_system.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * Payload para el endpoint {@code PUT /api/admin/houses/{id}/status}.
 * Publica o despublica una unidad en el portal público.
 */
@Getter
@Setter
public class HouseStatusRequest {

    @NotNull(message = "El campo published es obligatorio")
    private Boolean published;
}