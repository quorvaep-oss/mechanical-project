package com.api.mecanica.catalogo;

import com.api.mecanica.catalogo.dto.ServicoRequest;
import com.api.mecanica.catalogo.dto.ServicoResponse;
import com.api.mecanica.security.Permissoes;
import com.api.mecanica.shared.dto.PageResponse;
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

@Tag(name = "Catálogo de serviços")
@RestController
@RequestMapping("/servicos")
@RequiredArgsConstructor
public class ServicoController {

    private final ServicoService service;

    @PreAuthorize(Permissoes.GESTAO)
    @PostMapping
    public ResponseEntity<ServicoResponse> criar(@RequestBody @Valid ServicoRequest req) {
        ServicoResponse criado = service.criar(req);
        var uri = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criado.id()).toUri();
        return ResponseEntity.created(uri).body(criado);
    }

    @GetMapping
    public PageResponse<ServicoResponse> listar(
            @RequestParam(required = false) CategoriaServico categoria,
            @RequestParam(required = false) String termo,
            @PageableDefault(size = 20, sort = "descricao", direction = Sort.Direction.ASC) Pageable pageable) {
        return service.listar(categoria, termo, pageable);
    }

    @GetMapping("/{id}")
    public ServicoResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PreAuthorize(Permissoes.GESTAO)
    @PutMapping("/{id}")
    public ServicoResponse atualizar(@PathVariable Long id, @RequestBody @Valid ServicoRequest req) {
        return service.atualizar(id, req);
    }

    @PreAuthorize(Permissoes.GESTAO)
    @PatchMapping("/{id}/inativar")
    public ServicoResponse inativar(@PathVariable Long id) {
        return service.alterarAtivo(id, false);
    }

    @PreAuthorize(Permissoes.GESTAO)
    @PatchMapping("/{id}/ativar")
    public ServicoResponse ativar(@PathVariable Long id) {
        return service.alterarAtivo(id, true);
    }
}
