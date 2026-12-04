package com.api.mecanica.ordemservico.pagamento.dto;

import com.api.mecanica.ordemservico.pagamento.FormaPagamento;
import com.api.mecanica.ordemservico.pagamento.Pagamento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagamentoResponse(
        Long id,
        FormaPagamento forma,
        BigDecimal valor,
        Integer parcelas,
        LocalDateTime dataPagamento,
        String registradoPor,
        String observacao
) {

    public static PagamentoResponse de(Pagamento p) {
        return new PagamentoResponse(p.getId(), p.getForma(), p.getValor(), p.getParcelas(), p.getDataPagamento(),
                p.getUsuario().getNome(), p.getObservacao());
    }
}
