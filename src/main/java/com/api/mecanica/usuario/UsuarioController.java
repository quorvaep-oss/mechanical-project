package com.api.mecanica.usuario;

import com.api.mecanica.security.Permissoes;
import com.api.mecanica.security.UsuarioLogado;
import com.api.mecanica.shared.dto.PageResponse;
import com.api.mecanica.usuario.dto.AlterarSenhaRequest;
import com.api.mecanica.usuario.dto.UsuarioRequest;
import com.api.mecanica.usuario.dto.UsuarioResponse;
import com.api.mecanica.usuario.dto.UsuarioUpdateRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@Tag(name = "Usuários")
@RestController
@RequestMapping("/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService service;
    private final UsuarioLogado usuarioLogado;

    @Operation(summary = "Dados do usuário logado")
    @PreAuthorize(Permissoes.AUTENTICADO)
    @GetMapping("/me")
    public UsuarioResponse me() {
        return service.buscar(usuarioLogado.id());
    }

    @Operation(summary = "Troca a senha do usuário logado")
    @PreAuthorize(Permissoes.AUTENTICADO)
    @PatchMapping("/me/senha")
    public ResponseEntity<Void> alterarMinhaSenha(@RequestBody @Valid AlterarSenhaRequest req) {
        service.alterarSenha(usuarioLogado.id(), req);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize(Permissoes.ADMIN)
    @PostMapping
    public ResponseEntity<UsuarioResponse> criar(@RequestBody @Valid UsuarioRequest req) {
        UsuarioResponse criado = service.criar(req);
        var uri = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criado.id()).toUri();
        return ResponseEntity.created(uri).body(criado);
    }

    @Operation(summary = "Lista usuários (use perfil=MECANICO para escolher mecânicos)")
    @PreAuthorize(Permissoes.GESTAO)
    @GetMapping
    public PageResponse<UsuarioResponse> listar(
            @RequestParam(required = false) Perfil perfil,
            @PageableDefault(size = 20, sort = "nome", direction = Sort.Direction.ASC) Pageable pageable) {
        return service.listar(perfil, pageable);
    }

    @PreAuthorize(Permissoes.ADMIN)
    @GetMapping("/{id}")
    public UsuarioResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PreAuthorize(Permissoes.ADMIN)
    @PutMapping("/{id}")
    public UsuarioResponse atualizar(@PathVariable Long id, @RequestBody @Valid UsuarioUpdateRequest req) {
        return service.atualizar(id, req);
    }

    @Operation(summary = "Redefine a senha de um usuário (admin)")
    @PreAuthorize(Permissoes.ADMIN)
    @PatchMapping("/{id}/senha")
    public ResponseEntity<Void> alterarSenha(@PathVariable Long id, @RequestBody @Valid AlterarSenhaRequest req) {
        service.alterarSenha(id, req);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Desativa o usuário (não exclui, preserva o histórico)")
    @PreAuthorize(Permissoes.ADMIN)
    @PatchMapping("/{id}/desativar")
    public UsuarioResponse desativar(@PathVariable Long id) {
        return service.desativar(id);
    }

    @PreAuthorize(Permissoes.ADMIN)
    @PatchMapping("/{id}/ativar")
    public UsuarioResponse ativar(@PathVariable Long id) {
        return service.ativar(id);
    }
}
