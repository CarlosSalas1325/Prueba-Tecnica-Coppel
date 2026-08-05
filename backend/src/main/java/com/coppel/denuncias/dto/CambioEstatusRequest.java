package com.coppel.denuncias.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** El administrador solo puede cerrar el caso como Finalizada o Cancelada. */
public record CambioEstatusRequest(

        @NotBlank(message = "Selecciona el estatus")
        @Pattern(regexp = "FINALIZADA|CANCELADA",
                 message = "El estatus solo puede ser FINALIZADA o CANCELADA")
        String codigoEstatus,

        @Size(max = 2000, message = "El comentario no debe exceder 2000 caracteres")
        String comentario
) {
}
