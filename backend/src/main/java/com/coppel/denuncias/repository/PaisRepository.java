package com.coppel.denuncias.repository;

import com.coppel.denuncias.entity.Pais;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaisRepository extends JpaRepository<Pais, Integer> {

    List<Pais> findByActivoTrueOrderByNombreAsc();
}
