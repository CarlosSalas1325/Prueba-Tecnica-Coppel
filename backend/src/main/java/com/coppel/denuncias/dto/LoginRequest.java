package com.coppel.denuncias.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(

        @NotBlank(message = "Captura el usuario")
        String usuario,

        @NotBlank(message = "Captura la contrasena")
        String password
) {
}
