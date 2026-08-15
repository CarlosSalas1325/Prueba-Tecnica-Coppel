package com.coppel.denuncias.controller;

import com.coppel.denuncias.dto.DenunciaCreadaResponse;
import com.coppel.denuncias.dto.NuevaDenunciaRequest;
import com.coppel.denuncias.dto.SeguimientoRequest;
import com.coppel.denuncias.dto.SeguimientoResponse;
import com.coppel.denuncias.service.DenunciaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;


/** Endpoints publicos usados por el denunciante. */
@RestController
@RequestMapping("/api/denuncias")
@RequiredArgsConstructor
@Tag(name = "Denuncias (portal publico)")
public class DenunciaController {

    private final DenunciaService denunciaService;

    /** CU1: registro de la denuncia. Devuelve el folio de 5 digitos. */
    @PostMapping
    @Operation(summary = "Registra una nueva denuncia y genera su folio")
    public ResponseEntity<DenunciaCreadaResponse> registrar(@Valid @RequestBody NuevaDenunciaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(denunciaService.registrar(request));
    }

    /**
     * CU2: seguimiento con folio + contrasena.
     * Se usa POST porque la contrasena viaja en el cuerpo y no en la URL.
     */
    @PostMapping("/seguimiento")
    @Operation(summary = "Consulta el estatus y el historial de comentarios de un folio")
    public ResponseEntity<SeguimientoResponse> seguimiento(@Valid @RequestBody SeguimientoRequest request) {
        return ResponseEntity.ok(denunciaService.consultarSeguimiento(request));
    }

    @PutMapping("path/{id}")
    public String putMethodName(@PathVariable String id, @RequestBody String entity) {
        
        
        return entity;
    }
}
