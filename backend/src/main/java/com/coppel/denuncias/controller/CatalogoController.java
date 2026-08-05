package com.coppel.denuncias.controller;

import com.coppel.denuncias.dto.CatalogoDTO;
import com.coppel.denuncias.dto.EstatusDTO;
import com.coppel.denuncias.dto.PaisDTO;
import com.coppel.denuncias.service.CatalogoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Catalogos que alimentan los combos del portal. */
@RestController
@RequestMapping("/api/catalogos")
@RequiredArgsConstructor
@Tag(name = "Catalogos")
public class CatalogoController {

    private final CatalogoService catalogoService;

    @GetMapping("/empresas")
    @Operation(summary = "Lista las empresas u organizaciones del grupo")
    public ResponseEntity<List<CatalogoDTO>> empresas() {
        return ResponseEntity.ok(catalogoService.listarEmpresas());
    }

    @GetMapping("/paises")
    @Operation(summary = "Lista los paises disponibles")
    public ResponseEntity<List<PaisDTO>> paises() {
        return ResponseEntity.ok(catalogoService.listarPaises());
    }

    @GetMapping("/paises/{idPais}/estados")
    @Operation(summary = "Lista los estados del pais indicado")
    public ResponseEntity<List<CatalogoDTO>> estados(@PathVariable Integer idPais) {
        return ResponseEntity.ok(catalogoService.listarEstadosPorPais(idPais));
    }

    @GetMapping("/estatus")
    @Operation(summary = "Lista los estatus de cierre disponibles para el administrador")
    public ResponseEntity<List<EstatusDTO>> estatus() {
        return ResponseEntity.ok(catalogoService.listarEstatusDeCierre());
    }
}
