package com.coppel.denuncias.service;

import com.coppel.denuncias.dto.LoginRequest;
import com.coppel.denuncias.dto.LoginResponse;
import com.coppel.denuncias.entity.Usuario;
import com.coppel.denuncias.exception.CredencialesInvalidasException;
import com.coppel.denuncias.repository.UsuarioRepository;
import com.coppel.denuncias.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Autenticacion del portal administrativo. */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {

        Usuario usuario = usuarioRepository.findByUsuarioAndActivoTrue(request.usuario())
                .orElseThrow(() -> new CredencialesInvalidasException("Usuario o contrasena incorrectos"));

        if (!passwordEncoder.matches(request.password(), usuario.getPasswordHash())) {
            throw new CredencialesInvalidasException("Usuario o contrasena incorrectos");
        }

        String token = jwtService.generarToken(usuario.getUsuario(), usuario.getRol());

        return new LoginResponse(
                token,
                usuario.getUsuario(),
                usuario.getNombreCompleto(),
                usuario.getRol(),
                jwtService.getExpiracionSegundos());
    }
}
