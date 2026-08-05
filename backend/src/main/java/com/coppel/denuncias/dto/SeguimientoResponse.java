package com.coppel.denuncias.dto;

import java.time.LocalDateTime;
import java.util.List;

/** Respuesta del CU2: folio, estatus e historial de comentarios. */
public record SeguimientoResponse(
        String folio,
        String empresa,
        String estatus,
        String codigoEstatus,
        LocalDateTime fechaRegistro,
        List<ComentarioDTO> historialComentarios
) {
}
