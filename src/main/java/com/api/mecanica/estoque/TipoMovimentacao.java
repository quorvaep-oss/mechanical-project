package com.api.mecanica.estoque;

public enum TipoMovimentacao {
    /** Compra / recebimento de mercadoria. */
    ENTRADA,
    /** Peça aplicada em uma OS. */
    SAIDA,
    /** Correção de inventário (contagem física). */
    AJUSTE,
    /** Devolução ao estoque de peça aplicada em OS cancelada. */
    ESTORNO
}
