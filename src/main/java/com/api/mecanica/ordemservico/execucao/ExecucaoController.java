package com.api.mecanica.ordemservico.execucao;

import com.api.mecanica.ordemservico.execucao.dto.AtribuirMecanicoRequest;
import com.api.mecanica.ordemservico.execucao.dto.ItemExecucaoResponse;
import com.api.mecanica.ordemservico.orcamento.dto.ItemPecaResponse;
import com.api.mecanica.security.Permissoes;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Execução (oficina)")
@RestController
@RequiredArgsConstructor
public class ExecucaoController {

    private final ExecucaoService service;

    @Operation(summary = "Atribui um mecânico a um serviço aprovado")
    @PreAuthorize(Permissoes.GESTAO)
    @PatchMapping("/ordens-servico/{osId}/itens-servico/{itemId}/mecanico")
    public ItemExecucaoResponse atribuirMecanico(@PathVariable Long osId, @PathVariable Long itemId,
                                                 @RequestBody @Valid AtribuirMecanicoRequest req) {
        return service.atribuirMecanico(osId, itemId, req.mecanicoId());
    }

    @Operation(summary = "Inicia o serviço (mecânico só inicia os seus ou pega um item sem mecânico)")
    @PreAuthorize(Permissoes.OFICINA)
    @PostMapping("/ordens-servico/{osId}/itens-servico/{itemId}/iniciar")
    public ItemExecucaoResponse iniciar(@PathVariable Long osId, @PathVariable Long itemId) {
        return service.iniciar(osId, itemId);
    }

    @PreAuthorize(Permissoes.OFICINA)
    @PostMapping("/ordens-servico/{osId}/itens-servico/{itemId}/concluir")
    public ItemExecucaoResponse concluir(@PathVariable Long osId, @PathVariable Long itemId) {
        return service.concluir(osId, itemId);
    }

    @Operation(summary = "Aplica a peça no veículo e dá baixa no estoque")
    @PreAuthorize(Permissoes.OFICINA)
    @PostMapping("/ordens-servico/{osId}/itens-peca/{itemId}/aplicar")
    public ItemPecaResponse aplicarPeca(@PathVariable Long osId, @PathVariable Long itemId) {
        return service.aplicarPeca(osId, itemId);
    }

    @Operation(summary = "Fila de trabalho do mecânico logado")
    @PreAuthorize("hasRole('MECANICO')")
    @GetMapping("/mecanicos/me/itens")
    public List<ItemExecucaoResponse> meusItens() {
        return service.meusItens();
    }
}
