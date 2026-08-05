package com.coppel.denuncias.dto;

public record LoginResponse(
        String token,
        String usuario,
        String nombreCompleto,
        String rol,
        long expiraEnSegundos
) {
}
