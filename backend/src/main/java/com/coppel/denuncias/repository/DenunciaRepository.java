package com.coppel.denuncias.repository;

import com.coppel.denuncias.entity.Denuncia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface DenunciaRepository extends JpaRepository<Denuncia, Long> {

    Optional<Denuncia> findByFolio(String folio);

    boolean existsByFolio(String folio);

    List<Denuncia> findAllByOrderByFechaRegistroDesc();

    /**
     * Toma el siguiente valor de la secuencia de folios definida en el script SQL.
     */
    @Query(value = "SELECT nextval('seq_folio_denuncia')", nativeQuery = true)
    Long siguienteFolio();
}
