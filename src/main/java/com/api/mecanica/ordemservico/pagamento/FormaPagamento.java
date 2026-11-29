package com.api.mecanica.ordemservico.pagamento;

public enum FormaPagamento {
    DINHEIRO,
    PIX,
    CARTAO_DEBITO,
    CARTAO_CREDITO;

    public boolean permiteParcelamento() {
        return this == CARTAO_CREDITO;
    }
}
