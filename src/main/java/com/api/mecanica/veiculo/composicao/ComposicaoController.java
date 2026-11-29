package com.api.mecanica.veiculo.composicao;

import com.api.mecanica.security.Permissoes;
import com.api.mecanica.shared.dto.PageResponse;
import com.api.mecanica.veiculo.composicao.dto.ComposicaoRequest;
import com.api.mecanica.veiculo.composicao.dto.ComposicaoResponse;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@Tag(name = "Composições")
@RestController
@RequestMapping("/composicoes")
@RequiredArgsConstructor
public class ComposicaoController {

    private final ComposicaoService service;

    @Operation(summary = "Monta uma composição (ex.: bitrem = cavalo na posição 1 + 2 semirreboques)")
    @PreAuthorize(Permissoes.ATENDIMENTO)
    @PostMapping
    public ResponseEntity<ComposicaoResponse> montar(@RequestBody @Valid ComposicaoRequest req) {
        ComposicaoResponse criada = service.montar(req);
        var uri = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criada.id()).toUri();
        return ResponseEntity.created(uri).body(criada);
    }

    @GetMapping
    public PageResponse<ComposicaoResponse> listar(
            @RequestParam(required = false) Long clienteId,
            @RequestParam(defaultValue = "false") boolean somenteAtivas,
            @PageableDefault(size = 20, sort = "dataMontagem", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.listar(clienteId, somenteAtivas, pageable);
    }

    @GetMapping("/{id}")
    public ComposicaoResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @Operation(summary = "Composição ativa em que o veículo está engatado")
    @GetMapping("/veiculo/{veiculoId}/ativa")
    public ComposicaoResponse buscarAtivaDoVeiculo(@PathVariable Long veiculoId) {
        return service.buscarAtivaDoVeiculo(veiculoId);
    }

    @Operation(summary = "Desmonta a composição (o histórico é mantido)")
    @PreAuthorize(Permissoes.ATENDIMENTO)
    @PatchMapping("/{id}/desmontar")
    public ComposicaoResponse desmontar(@PathVariable Long id) {
        return service.desmontar(id);
    }
}
