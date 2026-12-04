package com.api.mecanica.veiculo;

import com.api.mecanica.security.Permissoes;
import com.api.mecanica.shared.dto.PageResponse;
import com.api.mecanica.veiculo.dto.AtualizarKmRequest;
import com.api.mecanica.veiculo.dto.VeiculoRequest;
import com.api.mecanica.veiculo.dto.VeiculoResponse;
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

@Tag(name = "Veículos")
@RestController
@RequestMapping("/veiculos")
@RequiredArgsConstructor
public class VeiculoController {

    private final VeiculoService service;

    @PreAuthorize(Permissoes.ATENDIMENTO)
    @PostMapping
    public ResponseEntity<VeiculoResponse> criar(@RequestBody @Valid VeiculoRequest req) {
        VeiculoResponse criado = service.criar(req);
        var uri = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criado.id()).toUri();
        return ResponseEntity.created(uri).body(criado);
    }

    @Operation(summary = "Lista veículos; filtre por clienteId para ver a frota de um cliente")
    @GetMapping
    public PageResponse<VeiculoResponse> listar(
            @RequestParam(required = false) Long clienteId,
            @PageableDefault(size = 20, sort = "placa", direction = Sort.Direction.ASC) Pageable pageable) {
        return service.listar(clienteId, pageable);
    }

    @GetMapping("/{id}")
    public VeiculoResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @GetMapping("/placa/{placa}")
    public VeiculoResponse buscarPorPlaca(@PathVariable String placa) {
        return service.buscarPorPlaca(placa);
    }

    @PreAuthorize(Permissoes.ATENDIMENTO)
    @PutMapping("/{id}")
    public VeiculoResponse atualizar(@PathVariable Long id, @RequestBody @Valid VeiculoRequest req) {
        return service.atualizar(id, req);
    }

    @Operation(summary = "Atualiza o hodômetro (não aceita valor menor que o atual)")
    @PreAuthorize(Permissoes.ATENDIMENTO)
    @PatchMapping("/{id}/km")
    public VeiculoResponse atualizarKm(@PathVariable Long id, @RequestBody @Valid AtualizarKmRequest req) {
        return service.atualizarKm(id, req.km());
    }

    @PreAuthorize(Permissoes.ATENDIMENTO)
    @PatchMapping("/{id}/inativar")
    public VeiculoResponse inativar(@PathVariable Long id) {
        return service.inativar(id);
    }

    @PreAuthorize(Permissoes.ATENDIMENTO)
    @PatchMapping("/{id}/ativar")
    public VeiculoResponse ativar(@PathVariable Long id) {
        return service.ativar(id);
    }
}
