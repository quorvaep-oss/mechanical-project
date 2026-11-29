package com.api.mecanica.usuario.dto;

import com.api.mecanica.usuario.Perfil;
import com.api.mecanica.usuario.Usuario;

import java.time.LocalDateTime;

public record UsuarioResponse(
        Long id,
        String nome,
        String email,
        Perfil perfil,
        String especialidades,
        boolean ativo,
        LocalDateTime criadoEm
) {

    public static UsuarioResponse de(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNome(), u.getEmail(), u.getPerfil(),
                u.getEspecialidades(), u.isAtivo(), u.getCriadoEm());
    }
}
