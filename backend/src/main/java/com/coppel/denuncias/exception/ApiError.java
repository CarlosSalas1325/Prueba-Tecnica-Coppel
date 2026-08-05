package com.coppel.denuncias.exception;

import java.time.LocalDateTime;
import java.util.Map;

/** Cuerpo unificado de error que devuelve la API. */
public record ApiError(
        LocalDateTime fecha,
        int estado,
        String error,
        String mensaje,
        Map<String, String> detalles
) {
    public static ApiError de(int estado, String error, String mensaje) {
        return new ApiError(LocalDateTime.now(), estado, error, mensaje, null);
    }
}
