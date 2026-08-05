package com.coppel.denuncias.dto;

import java.time.LocalDateTime;

/** Respuesta del CU1: el folio que el denunciante debe conservar. */
public record DenunciaCreadaResponse(
        String folio,
        String mensaje,
        LocalDateTime fechaRegistro
) {
}
