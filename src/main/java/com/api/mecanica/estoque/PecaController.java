package com.api.mecanica.estoque;

import com.api.mecanica.estoque.dto.PecaRequest;
import com.api.mecanica.estoque.dto.PecaResponse;
import com.api.mecanica.security.Permissoes;
import com.api.mecanica.shared.dto.PageResponse;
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

import java.util.List;

@Tag(name = "Peças")
@RestController
@RequestMapping("/pecas")
@RequiredArgsConstructor
public class PecaController {

    private final PecaService service;

    @Operation(summary = "Cadastra peça (o saldo começa em zero; use /estoque/entradas)")
    @PreAuthorize(Permissoes.GESTAO)
    @PostMapping
    public ResponseEntity<PecaResponse> criar(@RequestBody @Valid PecaRequest req) {
        PecaResponse criada = service.criar(req);
        var uri = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criada.id()).toUri();
        return ResponseEntity.created(uri).body(criada);
    }

    @Operation(summary = "Lista peças; 'termo' busca por código ou descrição")
    @GetMapping
    public PageResponse<PecaResponse> listar(
            @RequestParam(required = false) String termo,
            @PageableDefault(size = 20, sort = "descricao", direction = Sort.Direction.ASC) Pageable pageable) {
        return service.listar(termo, pageable);
    }

    @GetMapping("/abaixo-do-minimo")
    public List<PecaResponse> abaixoDoMinimo() {
        return service.listarAbaixoDoMinimo();
    }

    @GetMapping("/{id}")
    public PecaResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PreAuthorize(Permissoes.GESTAO)
    @PutMapping("/{id}")
    public PecaResponse atualizar(@PathVariable Long id, @RequestBody @Valid PecaRequest req) {
        return service.atualizar(id, req);
    }

    @PreAuthorize(Permissoes.GESTAO)
    @PatchMapping("/{id}/inativar")
    public PecaResponse inativar(@PathVariable Long id) {
        return service.alterarAtivo(id, false);
    }

    @PreAuthorize(Permissoes.GESTAO)
    @PatchMapping("/{id}/ativar")
    public PecaResponse ativar(@PathVariable Long id) {
        return service.alterarAtivo(id, true);
    }
}
