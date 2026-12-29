package com.inmobiliaria.real_estate_system.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Datos para crear o actualizar una unidad funcional ({@code house}).
 * Incluye los atributos de publicación argentinos: expensas, cocheras,
 * bauleras, mascotas y amoblado.
 */
@Getter
@Setter
public class HouseRequest {

    @NotNull(message = "El building_id es obligatorio")
    private Long buildingId;

    @Size(max = 20, message = "El identificador de unidad no puede superar los 20 caracteres")
    private String unitLabel;

    @NotBlank(message = "El tipo es obligatorio (DEPTO, CASA, PH, LOCAL, COCHERA, BAULERA)")
    @Size(max = 50)
    private String type;

    @PositiveOrZero(message = "La superficie cubierta no puede ser negativa")
    private BigDecimal areaCovered;

    @NotNull(message = "La superficie total es obligatoria")
    @Positive(message = "La superficie total debe ser mayor a 0")
    private BigDecimal areaTotal;

    @NotNull(message = "El precio total es obligatorio")
    @Positive(message = "El precio total debe ser mayor a 0")
    private BigDecimal totalPrice;

    @Pattern(regexp = "USD|ARS", message = "La moneda debe ser USD o ARS")
    private String currency;

    @PositiveOrZero(message = "Las expensas no pueden ser negativas")
    private BigDecimal expenses;

    @Pattern(regexp = "N|S|E|O|NE|NO|SE|SO",
            message = "La orientación debe ser N, S, E, O, NE, NO, SE o SO")
    private String orientation;

    @Min(value = 0, message = "El piso no puede ser negativo")
    private Integer floor;

    @Min(value = 0, message = "Los dormitorios no pueden ser negativos")
    private Integer bedrooms;

    @Min(value = 0, message = "Los baños no pueden ser negativos")
    private Integer fullBathrooms;

    @Min(value = 0, message = "Las cocheras no pueden ser negativas")
    private Integer parkingLots;

    @Min(value = 0, message = "Las bauleras no pueden ser negativas")
    private Integer storageUnits;

    private Boolean furnished;

    private Boolean petsAllowed;

    @Size(max = 5000, message = "La descripción no puede superar los 5000 caracteres")
    private String description;
}