package com.api.mecanica.security.dto;

import com.api.mecanica.usuario.Perfil;

import java.time.Instant;

public record TokenResponse(
        String token,
        String tipo,
        Instant expiraEm,
        Long usuarioId,
        String nome,
        Perfil perfil
) {
}
