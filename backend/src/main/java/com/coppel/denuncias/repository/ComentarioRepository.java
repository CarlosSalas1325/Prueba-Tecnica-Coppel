package com.coppel.denuncias.repository;

import com.coppel.denuncias.entity.Comentario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ComentarioRepository extends JpaRepository<Comentario, Long> {

    List<Comentario> findByDenunciaIdOrderByFechaRegistroAsc(Long idDenuncia);
}
