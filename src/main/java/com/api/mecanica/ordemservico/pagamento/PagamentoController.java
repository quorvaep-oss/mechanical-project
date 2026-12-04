package com.api.mecanica.ordemservico.pagamento;

import com.api.mecanica.ordemservico.pagamento.dto.PagamentoRequest;
import com.api.mecanica.ordemservico.pagamento.dto.PagamentoResponse;
import com.api.mecanica.security.Permissoes;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Pagamentos")
@RestController
@RequestMapping("/ordens-servico/{osId}/pagamentos")
@RequiredArgsConstructor
public class PagamentoController {

    private final PagamentoService service;

    @Operation(summary = "Registra pagamento da OS concluída; ao quitar, a OS vai para FATURADA")
    @PreAuthorize(Permissoes.ATENDIMENTO)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PagamentoResponse registrar(@PathVariable Long osId, @RequestBody @Valid PagamentoRequest req) {
        return service.registrar(osId, req);
    }

    @PreAuthorize(Permissoes.ATENDIMENTO)
    @GetMapping
    public List<PagamentoResponse> listar(@PathVariable Long osId) {
        return service.listar(osId);
    }
}
