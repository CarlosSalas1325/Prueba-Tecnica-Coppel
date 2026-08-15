package com.coppel.denuncias.service;

import com.coppel.denuncias.dto.*;
import com.coppel.denuncias.entity.*;
import com.coppel.denuncias.exception.CredencialesInvalidasException;
import com.coppel.denuncias.exception.RecursoNoEncontradoException;
import com.coppel.denuncias.exception.ReglaNegocioException;
import com.coppel.denuncias.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Reglas de negocio de los tres casos de uso:
 *   CU1 registrar denuncia, CU2 seguimiento por folio, CU3 gestion del administrador.
 */
@Service
@RequiredArgsConstructor
public class DenunciaService {

    private static final String MENSAJE_EXITO = "Registro de denuncia exitoso";

    private final DenunciaRepository denunciaRepository;
    private final ComentarioRepository comentarioRepository;
    private final EmpresaRepository empresaRepository;
    private final PaisRepository paisRepository;
    private final EstadoRepository estadoRepository;
    private final EstatusDenunciaRepository estatusRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final DenunciaMapper mapper;

    // ------------------------------------------------------------------
    // CU1 - Registrar nuevo folio (denunciante)
    // ------------------------------------------------------------------
    @Transactional
    public DenunciaCreadaResponse registrar(NuevaDenunciaRequest request) {

        validarContrasena(request);
        validarContacto(request);

        Empresa empresa = empresaRepository.findById(request.idEmpresa())
                .orElseThrow(() -> new ReglaNegocioException("La empresa seleccionada no existe"));

        Pais pais = paisRepository.findById(request.idPais())
                .orElseThrow(() -> new ReglaNegocioException("El pais seleccionado no existe"));

        Estado estado = estadoRepository.findById(request.idEstado())
                .orElseThrow(() -> new ReglaNegocioException("El estado seleccionado no existe"));

        // El estado debe pertenecer al pais elegido
        if (!estado.getPais().getId().equals(pais.getId())) {
            throw new ReglaNegocioException("El estado seleccionado no corresponde al pais elegido");
        }

        EstatusDenuncia enProceso = estatusRepository.findByCodigo(EstatusDenuncia.EN_PROCESO)
                .orElseThrow(() -> new ReglaNegocioException("No esta configurado el estatus inicial"));

        Denuncia denuncia = new Denuncia();
        denuncia.setFolio(generarFolio());
        denuncia.setEmpresa(empresa);
        denuncia.setPais(pais);
        denuncia.setEstado(estado);
        denuncia.setNumeroCentro(request.numeroCentro());
        denuncia.setAnonimo(request.anonimo());

        if (Boolean.FALSE.equals(request.anonimo())) {
            denuncia.setNombreCompleto(request.nombreCompleto().trim());
            denuncia.setCorreo(request.correo().trim());
            denuncia.setTelefono(request.telefono().trim());
        }

        denuncia.setDetalle(request.detalle().trim());
        denuncia.setFechaHechos(request.fechaHechos());
        denuncia.setPasswordHash(passwordEncoder.encode(request.password()));
        denuncia.setEstatus(enProceso);
        denuncia.setFechaRegistro(LocalDateTime.now());

        Denuncia guardada = denunciaRepository.save(denuncia);

        return new DenunciaCreadaResponse(guardada.getFolio(), MENSAJE_EXITO, guardada.getFechaRegistro());
    }

    // ------------------------------------------------------------------
    // CU2 - Seguimiento de folio (denunciante)
    // ------------------------------------------------------------------
    @Transactional(readOnly = true)
    public SeguimientoResponse consultarSeguimiento(SeguimientoRequest request) {

        Denuncia denuncia = denunciaRepository.findByFolio(request.folio())
                // Mismo mensaje para folio inexistente y contrasena incorrecta:
                // asi no se puede averiguar que folios existen probando numeros.
                .orElseThrow(() -> new CredencialesInvalidasException("Folio o contrasena incorrectos"));

        if (!passwordEncoder.matches(request.password(), denuncia.getPasswordHash())) {
            throw new CredencialesInvalidasException("Folio o contrasena incorrectos");
        }

        List<Comentario> comentarios = comentarioRepository
                .findByDenunciaIdOrderByFechaRegistroAsc(denuncia.getId());

        return mapper.aSeguimientoResponse(denuncia, comentarios);
    }

    // ------------------------------------------------------------------
    // CU3 - Portal administrativo
    // ------------------------------------------------------------------
    @Transactional(readOnly = true)
    public List<DenunciaResumenDTO> listarParaAdministrador() {
        return denunciaRepository.findAllByOrderByFechaRegistroDesc().stream()
                .map(mapper::aResumenDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public DenunciaDetalleDTO obtenerDetalle(String folio) {
        Denuncia denuncia = buscarPorFolio(folio);
        List<Comentario> comentarios = comentarioRepository
                .findByDenunciaIdOrderByFechaRegistroAsc(denuncia.getId());
        return mapper.aDetalleDTO(denuncia, comentarios);
    }

    /** Agrega un comentario a la bitacora sin modificar el estatus. */
    @Transactional
    public ComentarioDTO agregarComentario(String folio, NuevoComentarioRequest request, String nombreUsuario) {

        Denuncia denuncia = buscarPorFolio(folio);
        validarQueSigaAbierta(denuncia);

        Comentario comentario = new Comentario();
        comentario.setDenuncia(denuncia);
        comentario.setUsuario(buscarUsuario(nombreUsuario));
        comentario.setComentario(request.comentario().trim());
        comentario.setFechaRegistro(LocalDateTime.now());

        return mapper.aComentarioDTO(comentarioRepository.save(comentario));
    }

    /**
     * Cierra el caso como Finalizada o Cancelada y deja el movimiento
     * asentado en la bitacora, que es lo que exige el cumplimiento legal.
     */
    @Transactional
    public DenunciaDetalleDTO cambiarEstatus(String folio, CambioEstatusRequest request, String nombreUsuario) {

        Denuncia denuncia = buscarPorFolio(folio);
        validarQueSigaAbierta(denuncia);

        EstatusDenuncia nuevoEstatus = estatusRepository.findByCodigo(request.codigoEstatus())
                .orElseThrow(() -> new ReglaNegocioException("El estatus solicitado no existe"));

        if (!Boolean.TRUE.equals(nuevoEstatus.getEsFinal())) {
            throw new ReglaNegocioException("Solo se puede cambiar a un estatus de cierre");
        }

        denuncia.setEstatus(nuevoEstatus);
        denuncia.setFechaActualizacion(LocalDateTime.now());

        String texto = (request.comentario() == null || request.comentario().isBlank())
                ? "Cambio de estatus a " + nuevoEstatus.getNombre()
                : request.comentario().trim();

        Comentario movimiento = new Comentario();
        movimiento.setDenuncia(denuncia);
        movimiento.setUsuario(buscarUsuario(nombreUsuario));
        movimiento.setComentario(texto);
        movimiento.setEstatusResultante(nuevoEstatus);
        movimiento.setFechaRegistro(LocalDateTime.now());
        comentarioRepository.save(movimiento);

        denunciaRepository.save(denuncia);

        List<Comentario> comentarios = comentarioRepository
                .findByDenunciaIdOrderByFechaRegistroAsc(denuncia.getId());

        return mapper.aDetalleDTO(denuncia, comentarios);
    }

    /**
     * Reabre un caso ya cerrado y lo regresa a En proceso. El movimiento
     * queda asentado en la bitacora igual que el cierre.
     */
    @Transactional
    public DenunciaDetalleDTO reabrir(String folio, String nombreUsuario) {

        Denuncia denuncia = buscarPorFolio(folio);

        if (!Boolean.TRUE.equals(denuncia.getEstatus().getEsFinal())) {
            throw new ReglaNegocioException("La denuncia ya esta abierta o la fecha ya no estan en el rango permitido para reabrirla");
        }

        EstatusDenuncia enProceso = estatusRepository.findByCodigo(EstatusDenuncia.EN_PROCESO)
                .orElseThrow(() -> new ReglaNegocioException("No esta configurado el estatus En proceso"));

        denuncia.setEstatus(enProceso);
        denuncia.setFechaActualizacion(LocalDateTime.now());

        Comentario movimiento = new Comentario();
        movimiento.setDenuncia(denuncia);
        movimiento.setUsuario(buscarUsuario(nombreUsuario));
        movimiento.setComentario("Caso reabierto para continuar la investigacion");
        movimiento.setEstatusResultante(enProceso);
        movimiento.setFechaRegistro(LocalDateTime.now());
        comentarioRepository.save(movimiento);

        denunciaRepository.save(denuncia);

        List<Comentario> comentarios = comentarioRepository
                .findByDenunciaIdOrderByFechaRegistroAsc(denuncia.getId());

        return mapper.aDetalleDTO(denuncia, comentarios);
    }

    // ------------------------------------------------------------------
    // Apoyo
    // ------------------------------------------------------------------

    /**
     * Toma el siguiente valor de la secuencia y lo formatea a 5 digitos.
     * Se reintenta por seguridad ante una colision improbable.
     */
    private String generarFolio() {
        for (int intento = 0; intento < 5; intento++) {
            Long siguiente = denunciaRepository.siguienteFolio();
            String folio = String.format("%05d", siguiente);
            if (!denunciaRepository.existsByFolio(folio)) {
                return folio;
            }
        }
        throw new ReglaNegocioException("No fue posible generar el folio, intenta de nuevo");
    }

    private Denuncia buscarPorFolio(String folio) {
        return denunciaRepository.findByFolio(folio)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la denuncia con folio " + folio));
    }

    private Usuario buscarUsuario(String nombreUsuario) {
        return usuarioRepository.findByUsuarioAndActivoTrue(nombreUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
    }

    private void validarQueSigaAbierta(Denuncia denuncia) {
        if (Boolean.TRUE.equals(denuncia.getEstatus().getEsFinal())) {
            throw new ReglaNegocioException(
                    "La denuncia ya esta " + denuncia.getEstatus().getNombre().toLowerCase() + " y no admite cambios");
        }
    }

    private void validarContrasena(NuevaDenunciaRequest request) {
        if (!request.password().equals(request.confirmacionPassword())) {
            throw new ReglaNegocioException("La contrasena y su confirmacion no coinciden");
        }
    }

    private void validarContacto(NuevaDenunciaRequest request) {
        if (Boolean.FALSE.equals(request.anonimo())) {
            if (esVacio(request.nombreCompleto()) || esVacio(request.correo()) || esVacio(request.telefono())) {
                throw new ReglaNegocioException(
                        "Si no deseas permanecer anonimo, captura nombre completo, correo y telefono");
            }
        }
    }

    private boolean esVacio(String valor) {
        return valor == null || valor.isBlank();
    }
}
