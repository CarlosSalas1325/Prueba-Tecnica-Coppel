package com.coppel.denuncias.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

/**
 * Datos que envia el denunciante al terminar los 4 pasos del registro.
 * Todos los campos del PDF son obligatorios; las reglas que dependen de otro
 * campo (contacto y confirmacion de contrasena) se validan en el servicio.
 */
public record NuevaDenunciaRequest(

        // ---- Paso 1: datos de la denuncia ----
        @NotNull(message = "Selecciona la empresa u organizacion")
        Integer idEmpresa,

        @NotNull(message = "Selecciona el pais")
        Integer idPais,

        @NotNull(message = "Selecciona el estado")
        Integer idEstado,

        @NotNull(message = "Captura el numero de centro")
        @Positive(message = "El numero de centro debe ser mayor a cero")
        Integer numeroCentro,

        // ---- Paso 2: contacto ----
        @NotNull(message = "Indica si deseas permanecer anonimo")
        Boolean anonimo,

        @Size(max = 150, message = "El nombre no debe exceder 150 caracteres")
        String nombreCompleto,

        @Email(message = "Captura un correo electronico valido")
        @Size(max = 150)
        String correo,

        @Pattern(regexp = "^[0-9]{10,20}$", message = "El telefono debe tener entre 10 y 20 digitos")
        String telefono,

        // ---- Paso 3: detalle ----
        @NotBlank(message = "Describe el detalle de la denuncia")
        @Size(min = 10, max = 5000, message = "El detalle debe tener entre 10 y 5000 caracteres")
        String detalle,

        @NotNull(message = "Indica la fecha en que sucedieron los hechos")
        @PastOrPresent(message = "La fecha de los hechos no puede ser futura")
        LocalDate fechaHechos,

        @NotBlank(message = "Crea una contrasena para dar seguimiento")
        @Size(min = 8, max = 64, message = "La contrasena debe tener al menos 8 caracteres")
        String password,

        @NotBlank(message = "Confirma la contrasena")
        String confirmacionPassword
) {
}
