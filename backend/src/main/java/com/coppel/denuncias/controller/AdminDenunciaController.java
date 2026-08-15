package com.coppel.denuncias.controller;

import com.coppel.denuncias.dto.*;
import com.coppel.denuncias.service.DenunciaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * CU3: endpoints del portal administrativo.
 * Todos exigen un JWT valido (ver SecurityConfig).
 */
@RestController
@RequestMapping("/api/admin/denuncias")
@RequiredArgsConstructor
@Tag(name = "Denuncias (portal administrativo)")
@SecurityRequirement(name = "bearerAuth")
public class AdminDenunciaController {

    private final DenunciaService denunciaService;

    @GetMapping
    @Operation(summary = "Lista todas las denuncias registradas")
    public ResponseEntity<List<DenunciaResumenDTO>> listar() {
        return ResponseEntity.ok(denunciaService.listarParaAdministrador());
    }

    @GetMapping("/{folio}")
    @Operation(summary = "Ver detalle de una denuncia")
    public ResponseEntity<DenunciaDetalleDTO> detalle(@PathVariable String folio) {
        return ResponseEntity.ok(denunciaService.obtenerDetalle(folio));
    }

    @PostMapping("/{folio}/comentarios")
    @Operation(summary = "Agrega un comentario a la bitacora de la denuncia")
    public ResponseEntity<ComentarioDTO> comentar(@PathVariable String folio,
                                                  @Valid @RequestBody NuevoComentarioRequest request,
                                                  @AuthenticationPrincipal UserDetails usuario) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(denunciaService.agregarComentario(folio, request, usuario.getUsername()));
    }

    @PutMapping("/{folio}/estatus")
    @Operation(summary = "Cambia el estatus de la denuncia a Finalizada o Cancelada")
    public ResponseEntity<DenunciaDetalleDTO> cambiarEstatus(@PathVariable String folio,
                                                             @Valid @RequestBody CambioEstatusRequest request,
                                                             @AuthenticationPrincipal UserDetails usuario) {
        return ResponseEntity.ok(denunciaService.cambiarEstatus(folio, request, usuario.getUsername()));
    }

    @PutMapping("/{folio}/reabrir")
    @Operation(summary = "Reabre un caso cerrado y lo regresa a En proceso")
    public ResponseEntity<DenunciaDetalleDTO> reabrir(@PathVariable String folio,
                                                      @AuthenticationPrincipal UserDetails usuario) {
        return ResponseEntity.ok(denunciaService.reabrir(folio, usuario.getUsername()));
    }
}
