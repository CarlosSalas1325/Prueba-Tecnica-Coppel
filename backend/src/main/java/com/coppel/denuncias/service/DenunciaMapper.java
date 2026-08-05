package com.coppel.denuncias.service;

import com.coppel.denuncias.dto.*;
import com.coppel.denuncias.entity.Comentario;
import com.coppel.denuncias.entity.Denuncia;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Traduce entidades a DTOs. Aislar el mapeo evita exponer la entidad
 * (y datos sensibles como el hash de la contrasena) hacia el cliente.
 */
@Component
public class DenunciaMapper {

    public ComentarioDTO aComentarioDTO(Comentario c) {
        return new ComentarioDTO(
                c.getId(),
                c.getUsuario() != null ? c.getUsuario().getNombreCompleto() : "Sistema",
                c.getComentario(),
                c.getEstatusResultante() != null ? c.getEstatusResultante().getNombre() : null,
                c.getFechaRegistro());
    }

    public List<ComentarioDTO> aComentariosDTO(List<Comentario> comentarios) {
        return comentarios.stream().map(this::aComentarioDTO).toList();
    }

    public SeguimientoResponse aSeguimientoResponse(Denuncia d, List<Comentario> comentarios) {
        return new SeguimientoResponse(
                d.getFolio(),
                d.getEmpresa().getNombre(),
                d.getEstatus().getNombre(),
                d.getEstatus().getCodigo(),
                d.getFechaRegistro(),
                aComentariosDTO(comentarios));
    }

    public DenunciaResumenDTO aResumenDTO(Denuncia d) {
        return new DenunciaResumenDTO(
                d.getFolio(),
                d.getEmpresa().getNombre(),
                Boolean.TRUE.equals(d.getAnonimo()) ? "Anonimo" : d.getNombreCompleto(),
                d.getEstatus().getNombre(),
                d.getEstatus().getCodigo(),
                d.getFechaRegistro());
    }

    public DenunciaDetalleDTO aDetalleDTO(Denuncia d, List<Comentario> comentarios) {
        boolean anonimo = Boolean.TRUE.equals(d.getAnonimo());
        return new DenunciaDetalleDTO(
                d.getFolio(),
                d.getEmpresa().getNombre(),
                d.getPais().getNombre(),
                d.getEstado().getNombre(),
                d.getNumeroCentro(),
                anonimo,
                anonimo ? null : d.getNombreCompleto(),
                anonimo ? null : d.getCorreo(),
                anonimo ? null : d.getTelefono(),
                d.getDetalle(),
                d.getFechaHechos(),
                d.getEstatus().getNombre(),
                d.getEstatus().getCodigo(),
                Boolean.TRUE.equals(d.getEstatus().getEsFinal()),
                d.getFechaRegistro(),
                d.getFechaActualizacion(),
                aComentariosDTO(comentarios));
    }
}
