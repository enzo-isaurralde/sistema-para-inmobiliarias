package com.inmobiliaria.real_estate_system.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Datos para crear o actualizar un emprendimiento/edificio ({@code brand}).
 */
@Getter
@Setter
public class BrandRequest {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 150, message = "El nombre no puede superar los 150 caracteres")
    private String name;

    @NotBlank(message = "La región es obligatoria")
    @Size(max = 100, message = "La región no puede superar los 100 caracteres")
    private String region;

    @NotBlank(message = "La dirección es obligatoria")
    @Size(max = 255, message = "La dirección no puede superar los 255 caracteres")
    private String address;

    @DecimalMin(value = "0.0", inclusive = false, message = "El precio promedio debe ser positivo")
    private BigDecimal averagePrice;

    @Size(max = 255)
    private String coverImage;

    /**
     * Estado del emprendimiento. Si no se envía, el servicio asume ACTIVE.
     * Valores permitidos: ACTIVE, INACTIVE, SOLD_OUT.
     */
    @Pattern(regexp = "ACTIVE|INACTIVE|SOLD_OUT",
            message = "El estado debe ser ACTIVE, INACTIVE o SOLD_OUT")
    private String status;
}