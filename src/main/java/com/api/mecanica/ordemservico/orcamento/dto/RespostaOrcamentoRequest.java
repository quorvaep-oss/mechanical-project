package com.api.mecanica.ordemservico.orcamento.dto;

import java.util.Set;

/**
 * Resposta do cliente ao orçamento.
 * Use aprovarTodos=true, ou informe os ids dos itens aprovados (os não informados ficam reprovados).
 * Sem nenhum item aprovado, o orçamento fica REPROVADO.
 */
public record RespostaOrcamentoRequest(
        boolean aprovarTodos,
        Set<Long> itensServicoAprovados,
        Set<Long> itensPecaAprovados
) {

    public Set<Long> servicos() {
        return itensServicoAprovados == null ? Set.of() : itensServicoAprovados;
    }

    public Set<Long> pecas() {
        return itensPecaAprovados == null ? Set.of() : itensPecaAprovados;
    }
}
