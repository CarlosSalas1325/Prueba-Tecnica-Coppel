package com.coppel.denuncias.repository;

import com.coppel.denuncias.entity.EstatusDenuncia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EstatusDenunciaRepository extends JpaRepository<EstatusDenuncia, Integer> {

    Optional<EstatusDenuncia> findByCodigo(String codigo);

    /** Solo los estatus de cierre: son los unicos que aplica el administrador. */
    List<EstatusDenuncia> findByEsFinalTrueOrderByNombreAsc();
}
