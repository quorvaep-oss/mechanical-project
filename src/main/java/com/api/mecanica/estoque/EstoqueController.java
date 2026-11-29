package com.api.mecanica.estoque;

import com.api.mecanica.estoque.dto.AjusteEstoqueRequest;
import com.api.mecanica.estoque.dto.EntradaEstoqueRequest;
import com.api.mecanica.estoque.dto.MovimentacaoResponse;
import com.api.mecanica.security.Permissoes;
import com.api.mecanica.shared.dto.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Estoque")
@RestController
@RequestMapping("/estoque")
@RequiredArgsConstructor
public class EstoqueController {

    private final EstoqueService service;

    @Operation(summary = "Entrada de mercadoria (compra/recebimento)")
    @PreAuthorize(Permissoes.GESTAO)
    @PostMapping("/entradas")
    @ResponseStatus(HttpStatus.CREATED)
    public MovimentacaoResponse entrada(@RequestBody @Valid EntradaEstoqueRequest req) {
        return service.registrarEntrada(req);
    }

    @Operation(summary = "Ajuste de inventário: informe o saldo contado e o motivo")
    @PreAuthorize(Permissoes.GESTAO)
    @PostMapping("/ajustes")
    @ResponseStatus(HttpStatus.CREATED)
    public MovimentacaoResponse ajuste(@RequestBody @Valid AjusteEstoqueRequest req) {
        return service.ajustar(req);
    }

    @Operation(summary = "Extrato de movimentações de uma peça (mais recentes primeiro)")
    @GetMapping("/pecas/{pecaId}/movimentacoes")
    public PageResponse<MovimentacaoResponse> extrato(@PathVariable Long pecaId,
                                                      @PageableDefault(size = 20) Pageable pageable) {
        return service.extrato(pecaId, pageable);
    }
}
