package com.coppel.denuncias.repository;

import com.coppel.denuncias.entity.Estado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EstadoRepository extends JpaRepository<Estado, Integer> {

    /** Estados de un pais: alimenta el combo dependiente del paso 1. */
    List<Estado> findByPaisIdAndActivoTrueOrderByNombreAsc(Integer idPais);
}
