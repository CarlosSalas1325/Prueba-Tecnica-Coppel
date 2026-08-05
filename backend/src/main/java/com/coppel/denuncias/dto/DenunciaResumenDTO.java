package com.coppel.denuncias.dto;

import java.time.LocalDateTime;

/** Renglon del listado del portal administrativo. */
public record DenunciaResumenDTO(
        String folio,
        String empresa,
        String denunciante,
        String estatus,
        String codigoEstatus,
        LocalDateTime fechaRegistro
) {
}
