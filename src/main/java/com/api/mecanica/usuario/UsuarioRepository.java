package com.api.mecanica.usuario;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    boolean existsByPerfilAndAtivoTrue(Perfil perfil);

    long countByPerfilAndAtivoTrueAndIdNot(Perfil perfil, Long id);

    Page<Usuario> findByPerfil(Perfil perfil, Pageable pageable);
}
