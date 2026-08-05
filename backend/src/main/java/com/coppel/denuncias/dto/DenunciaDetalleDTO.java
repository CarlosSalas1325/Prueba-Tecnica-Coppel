package com.coppel.denuncias.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Detalle completo que ve el administrador al dar clic en "Ver detalle". */
public record DenunciaDetalleDTO(
        String folio,
        String empresa,
        String pais,
        String estado,
        Integer numeroCentro,
        Boolean anonimo,
        String nombreCompleto,
        String correo,
        String telefono,
        String detalle,
        LocalDate fechaHechos,
        String estatus,
        String codigoEstatus,
        Boolean cerrada,
        LocalDateTime fechaRegistro,
        LocalDateTime fechaActualizacion,
        List<ComentarioDTO> comentarios
) {
}
