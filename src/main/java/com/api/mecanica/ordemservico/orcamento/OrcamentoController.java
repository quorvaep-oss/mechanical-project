package com.api.mecanica.ordemservico.orcamento;

import com.api.mecanica.ordemservico.orcamento.dto.CriarOrcamentoRequest;
import com.api.mecanica.ordemservico.orcamento.dto.ItemPecaRequest;
import com.api.mecanica.ordemservico.orcamento.dto.ItemServicoRequest;
import com.api.mecanica.ordemservico.orcamento.dto.OrcamentoResponse;
import com.api.mecanica.ordemservico.orcamento.dto.RespostaOrcamentoRequest;
import com.api.mecanica.security.Permissoes;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Orçamentos")
@RestController
@RequestMapping("/ordens-servico/{osId}/orcamentos")
@RequiredArgsConstructor
public class OrcamentoController {

    private final OrcamentoService service;

    @Operation(summary = "Cria um orçamento em RASCUNHO (INICIAL ou, após aprovação, COMPLEMENTAR)")
    @PreAuthorize(Permissoes.ATENDIMENTO)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrcamentoResponse criar(@PathVariable Long osId, @RequestBody(required = false) @Valid CriarOrcamentoRequest req) {
        return service.criar(osId, req);
    }

    @GetMapping
    public List<OrcamentoResponse> listar(@PathVariable Long osId) {
        return service.listar(osId);
    }

    @GetMapping("/{orcamentoId}")
    public OrcamentoResponse buscar(@PathVariable Long osId, @PathVariable Long orcamentoId) {
        return service.buscar(osId, orcamentoId);
    }

    @Operation(summary = "Inclui serviço (valores padrão do catálogo se não informados)")
    @PreAuthorize(Permissoes.ATENDIMENTO)
    @PostMapping("/{orcamentoId}/itens-servico")
    @ResponseStatus(HttpStatus.CREATED)
    public OrcamentoResponse adicionarItemServico(@PathVariable Long osId, @PathVariable Long orcamentoId,
                                                  @RequestBody @Valid ItemServicoRequest req) {
        return service.adicionarItemServico(osId, orcamentoId, req);
    }

    @Operation(summary = "Inclui peça (preço de venda da peça se valorUnitario não for informado)")
    @PreAuthorize(Permissoes.ATENDIMENTO)
    @PostMapping("/{orcamentoId}/itens-peca")
    @ResponseStatus(HttpStatus.CREATED)
    public OrcamentoResponse adicionarItemPeca(@PathVariable Long osId, @PathVariable Long orcamentoId,
                                               @RequestBody @Valid ItemPecaRequest req) {
        return service.adicionarItemPeca(osId, orcamentoId, req);
    }

    @PreAuthorize(Permissoes.ATENDIMENTO)
    @DeleteMapping("/{orcamentoId}/itens-servico/{itemId}")
    public OrcamentoResponse removerItemServico(@PathVariable Long osId, @PathVariable Long orcamentoId,
                                                @PathVariable Long itemId) {
        return service.removerItemServico(osId, orcamentoId, itemId);
    }

    @PreAuthorize(Permissoes.ATENDIMENTO)
    @DeleteMapping("/{orcamentoId}/itens-peca/{itemId}")
    public OrcamentoResponse removerItemPeca(@PathVariable Long osId, @PathVariable Long orcamentoId,
                                             @PathVariable Long itemId) {
        return service.removerItemPeca(osId, orcamentoId, itemId);
    }

    @Operation(summary = "Envia ao cliente: bloqueia edição e coloca a OS em AGUARDANDO_APROVACAO")
    @PreAuthorize(Permissoes.ATENDIMENTO)
    @PostMapping("/{orcamentoId}/enviar")
    public OrcamentoResponse enviar(@PathVariable Long osId, @PathVariable Long orcamentoId) {
        return service.enviar(osId, orcamentoId);
    }

    @Operation(summary = "Registra a resposta do cliente: aprovarTodos ou lista de itens aprovados")
    @PreAuthorize(Permissoes.ATENDIMENTO)
    @PostMapping("/{orcamentoId}/resposta")
    public OrcamentoResponse responder(@PathVariable Long osId, @PathVariable Long orcamentoId,
                                       @RequestBody @Valid RespostaOrcamentoRequest req) {
        return service.responder(osId, orcamentoId, req);
    }
}
