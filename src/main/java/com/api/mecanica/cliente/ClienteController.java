package com.api.mecanica.cliente;

import com.api.mecanica.cliente.dto.ClienteRequest;
import com.api.mecanica.cliente.dto.ClienteResponse;
import com.api.mecanica.integracao.brasilapi.BrasilApiClient;
import com.api.mecanica.integracao.brasilapi.ConsultaCnpjResponse;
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

@Tag(name = "Clientes")
@RestController
@RequestMapping("/clientes")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteService service;
    private final BrasilApiClient brasilApiClient;

    @PreAuthorize(Permissoes.ATENDIMENTO)
    @PostMapping
    public ResponseEntity<ClienteResponse> criar(@RequestBody @Valid ClienteRequest req) {
        ClienteResponse criado = service.criar(req);
        var uri = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criado.id()).toUri();
        return ResponseEntity.created(uri).body(criado);
    }

    @Operation(summary = "Lista clientes; 'termo' busca por nome ou CPF/CNPJ")
    @GetMapping
    public PageResponse<ClienteResponse> listar(
            @RequestParam(required = false) String termo,
            @PageableDefault(size = 20, sort = "nome", direction = Sort.Direction.ASC) Pageable pageable) {
        return service.listar(termo, pageable);
    }

    @Operation(summary = "Consulta um CNPJ na Receita (BrasilAPI) para pré-preencher o cadastro")
    @PreAuthorize(Permissoes.ATENDIMENTO)
    @GetMapping("/consulta-cnpj/{cnpj}")
    public ConsultaCnpjResponse consultarCnpj(@PathVariable String cnpj) {
        return brasilApiClient.consultarCnpj(cnpj);
    }

    @GetMapping("/{id}")
    public ClienteResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PreAuthorize(Permissoes.ATENDIMENTO)
    @PutMapping("/{id}")
    public ClienteResponse atualizar(@PathVariable Long id, @RequestBody @Valid ClienteRequest req) {
        return service.atualizar(id, req);
    }

    @Operation(summary = "Inativa o cliente (não exclui, preserva o histórico)")
    @PreAuthorize(Permissoes.ATENDIMENTO)
    @PatchMapping("/{id}/inativar")
    public ClienteResponse inativar(@PathVariable Long id) {
        return service.inativar(id);
    }

    @PreAuthorize(Permissoes.ATENDIMENTO)
    @PatchMapping("/{id}/ativar")
    public ClienteResponse ativar(@PathVariable Long id) {
        return service.ativar(id);
    }
}
