package com.api.mecanica.usuario;

import com.api.mecanica.shared.dto.PageResponse;
import com.api.mecanica.shared.exception.RecursoNaoEncontradoException;
import com.api.mecanica.shared.exception.RegraNegocioException;
import com.api.mecanica.usuario.dto.AlterarSenhaRequest;
import com.api.mecanica.usuario.dto.UsuarioRequest;
import com.api.mecanica.usuario.dto.UsuarioResponse;
import com.api.mecanica.usuario.dto.UsuarioUpdateRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UsuarioResponse criar(UsuarioRequest req) {
        String email = normalizarEmail(req.email());
        if (repository.existsByEmailIgnoreCase(email)) {
            throw new RegraNegocioException("Já existe um usuário com o e-mail " + email);
        }
        Usuario usuario = new Usuario(req.nome().trim(), email,
                passwordEncoder.encode(req.senha()), req.perfil());
        usuario.setEspecialidades(req.especialidades());
        return UsuarioResponse.de(repository.save(usuario));
    }

    @Transactional
    public UsuarioResponse atualizar(Long id, UsuarioUpdateRequest req) {
        Usuario usuario = buscarEntidade(id);
        String email = normalizarEmail(req.email());
        if (repository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new RegraNegocioException("Já existe um usuário com o e-mail " + email);
        }
        if (usuario.getPerfil() == Perfil.ADMIN && req.perfil() != Perfil.ADMIN) {
            garantirOutroAdminAtivo(usuario);
        }
        usuario.setNome(req.nome().trim());
        usuario.setEmail(email);
        usuario.setPerfil(req.perfil());
        usuario.setEspecialidades(req.especialidades());
        return UsuarioResponse.de(usuario);
    }

    @Transactional
    public void alterarSenha(Long id, AlterarSenhaRequest req) {
        Usuario usuario = buscarEntidade(id);
        usuario.setSenha(passwordEncoder.encode(req.novaSenha()));
    }

    @Transactional
    public UsuarioResponse desativar(Long id) {
        Usuario usuario = buscarEntidade(id);
        if (usuario.getPerfil() == Perfil.ADMIN) {
            garantirOutroAdminAtivo(usuario);
        }
        usuario.setAtivo(false);
        return UsuarioResponse.de(usuario);
    }

    @Transactional
    public UsuarioResponse ativar(Long id) {
        Usuario usuario = buscarEntidade(id);
        usuario.setAtivo(true);
        return UsuarioResponse.de(usuario);
    }

    public UsuarioResponse buscar(Long id) {
        return UsuarioResponse.de(buscarEntidade(id));
    }

    public PageResponse<UsuarioResponse> listar(Perfil perfil, Pageable pageable) {
        Page<Usuario> pagina = perfil == null
                ? repository.findAll(pageable)
                : repository.findByPerfil(perfil, pageable);
        return PageResponse.of(pagina, UsuarioResponse::de);
    }

    public Usuario buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> RecursoNaoEncontradoException.de("Usuário", id));
    }

    /** Usado pela OS: só aceita usuários ativos com perfil MECANICO. */
    public Usuario buscarMecanicoAtivo(Long id) {
        Usuario usuario = buscarEntidade(id);
        if (!usuario.isMecanico() || !usuario.isAtivo()) {
            throw new RegraNegocioException("O usuário " + id + " não é um mecânico ativo");
        }
        return usuario;
    }

    private void garantirOutroAdminAtivo(Usuario admin) {
        if (repository.countByPerfilAndAtivoTrueAndIdNot(Perfil.ADMIN, admin.getId()) == 0) {
            throw new RegraNegocioException("O sistema precisa de pelo menos um administrador ativo");
        }
    }

    private static String normalizarEmail(String email) {
        return email.trim().toLowerCase();
    }
}
