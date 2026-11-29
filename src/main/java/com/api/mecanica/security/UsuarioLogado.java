package com.api.mecanica.security;

import com.api.mecanica.usuario.Perfil;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

/**
 * Acesso ao usuário da requisição atual (extraído do JWT).
 */
@Component
public class UsuarioLogado {

    public Long id() {
        return Long.valueOf(token().getToken().getSubject());
    }

    public boolean temPerfil(Perfil perfil) {
        return token().getAuthorities().stream()
                .anyMatch(a -> perfil.authority().equals(a.getAuthority()));
    }

    private JwtAuthenticationToken token() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof JwtAuthenticationToken jwt) {
            return jwt;
        }
        throw new InsufficientAuthenticationException("Requisição sem usuário autenticado");
    }
}
