package com.coppel.denuncias.dto;

import java.time.LocalDateTime;

public record ComentarioDTO(
        Long id,
        String autor,
        String comentario,
        String estatusResultante,
        LocalDateTime fechaRegistro
) {
}
