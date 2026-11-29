package com.api.mecanica.ordemservico.orcamento;

public enum StatusOrcamento {
    /** Em montagem: itens podem ser incluídos e removidos. */
    RASCUNHO,
    /** Enviado ao cliente, aguardando resposta. Não pode mais ser editado. */
    AGUARDANDO_APROVACAO,
    APROVADO,
    APROVADO_PARCIAL,
    REPROVADO;

    public boolean pendente() {
        return this == RASCUNHO || this == AGUARDANDO_APROVACAO;
    }

    public boolean comItensAprovados() {
        return this == APROVADO || this == APROVADO_PARCIAL;
    }
}
