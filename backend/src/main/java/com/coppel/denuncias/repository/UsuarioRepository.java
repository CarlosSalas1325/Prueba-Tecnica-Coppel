package com.coppel.denuncias.repository;

import com.coppel.denuncias.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findByUsuarioAndActivoTrue(String usuario);
}
