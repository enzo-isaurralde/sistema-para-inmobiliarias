package com.inmobiliaria.real_estate_system.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Datos para agendar una cita de visita ({@code appointment}).
 * La fecha debe ser futura; la validación de disponibilidad se hace en el servicio.
 */
@Getter
@Setter
public class AppointmentRequest {

    @NotNull(message = "El house_id es obligatorio")
    private Long houseId;

    @NotNull(message = "La fecha y hora de la visita es obligatoria")
    @Future(message = "La fecha de la visita debe ser futura")
    private LocalDateTime scheduledAt;

    @Size(max = 500, message = "Las notas no pueden superar los 500 caracteres")
    private String notes;
}