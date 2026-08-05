package com.coppel.denuncias.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NuevoComentarioRequest(

        @NotBlank(message = "Escribe el comentario")
        @Size(min = 3, max = 2000, message = "El comentario debe tener entre 3 y 2000 caracteres")
        String comentario
) {
}
