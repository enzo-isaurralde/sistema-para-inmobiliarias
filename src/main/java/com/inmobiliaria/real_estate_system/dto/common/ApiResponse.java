package com.inmobiliaria.real_estate_system.dto.common;

/**
 * Envoltorio estándar de todas las respuestas de la API.
 * Contrato: {@code { code, message, data }}.
 *
 * @param <T> tipo del payload en {@code data}
 */
public record ApiResponse<T>(int code, String message, T data) {

    /** Respuesta exitosa con payload. */
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(200, "OK", data);
    }

    /** Respuesta exitosa sin payload (ej: delete). */
    public static <T> ApiResponse<T> ok() {
        return new ApiResponse<>(200, "OK", null);
    }

    /** Respuesta de error genérica. */
    public static <T> ApiResponse<T> error(int code, String message) {
        return new ApiResponse<>(code, message, null);
    }
}