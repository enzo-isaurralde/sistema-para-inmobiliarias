package com.inmobiliaria.real_estate_system.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * Datos para crear o actualizar una torre/cuerpo ({@code building}).
 */
@Getter
@Setter
public class BuildingRequest {

    @NotNull(message = "El brand_id es obligatorio")
    private Long brandId;

    @NotBlank(message = "El nombre de la torre es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    private String name;

    @Min(value = 1, message = "La cantidad de pisos debe ser al menos 1")
    private Integer totalFloors;
}