package com.coppel.denuncias.service;

import com.coppel.denuncias.dto.CatalogoDTO;
import com.coppel.denuncias.dto.EstatusDTO;
import com.coppel.denuncias.dto.PaisDTO;
import com.coppel.denuncias.repository.EmpresaRepository;
import com.coppel.denuncias.repository.EstadoRepository;
import com.coppel.denuncias.repository.EstatusDenunciaRepository;
import com.coppel.denuncias.repository.PaisRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Alimenta los combos del paso 1 y el selector de estatus del portal admin. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CatalogoService {

    private final EmpresaRepository empresaRepository;
    private final PaisRepository paisRepository;
    private final EstadoRepository estadoRepository;
    private final EstatusDenunciaRepository estatusRepository;

    public List<CatalogoDTO> listarEmpresas() {
        return empresaRepository.findByActivoTrueOrderByNombreAsc().stream()
                .map(e -> new CatalogoDTO(e.getId(), e.getNombre()))
                .toList();
    }

    public List<PaisDTO> listarPaises() {
        return paisRepository.findByActivoTrueOrderByNombreAsc().stream()
                .map(p -> new PaisDTO(p.getId(), p.getNombre(), p.getCodigoIso()))
                .toList();
    }

    /** Estados que dependen del pais elegido (Argentina, EUA o Mexico). */
    public List<CatalogoDTO> listarEstadosPorPais(Integer idPais) {
        return estadoRepository.findByPaisIdAndActivoTrueOrderByNombreAsc(idPais).stream()
                .map(e -> new CatalogoDTO(e.getId(), e.getNombre()))
                .toList();
    }

    /** Solo Finalizada y Cancelada: son los estatus que puede aplicar el administrador. */
    public List<EstatusDTO> listarEstatusDeCierre() {
        return estatusRepository.findByEsFinalTrueOrderByNombreAsc().stream()
                .map(e -> new EstatusDTO(e.getId(), e.getCodigo(), e.getNombre()))
                .toList();
    }
}
