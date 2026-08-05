package com.coppel.denuncias.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** Credenciales que captura el denunciante para consultar su folio. */
public record SeguimientoRequest(

        @NotBlank(message = "Captura tu numero de folio")
        @Pattern(regexp = "^[0-9]{5}$", message = "El folio debe ser numerico de 5 digitos")
        String folio,

        @NotBlank(message = "Captura la contrasena de seguimiento")
        String password
) {
}
