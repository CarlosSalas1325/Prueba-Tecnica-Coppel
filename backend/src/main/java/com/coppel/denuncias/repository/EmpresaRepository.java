package com.coppel.denuncias.repository;

import com.coppel.denuncias.entity.Empresa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmpresaRepository extends JpaRepository<Empresa, Integer> {

    List<Empresa> findByActivoTrueOrderByNombreAsc();
}
