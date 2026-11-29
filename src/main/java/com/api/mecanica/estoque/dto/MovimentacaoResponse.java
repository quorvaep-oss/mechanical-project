package com.api.mecanica.estoque.dto;

import com.api.mecanica.estoque.MovimentacaoEstoque;
import com.api.mecanica.estoque.TipoMovimentacao;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MovimentacaoResponse(
        Long id,
        Long pecaId,
        String pecaCodigo,
        TipoMovimentacao tipo,
        BigDecimal quantidade,
        BigDecimal saldoAnterior,
        BigDecimal saldoPosterior,
        LocalDateTime data,
        String usuario,
        Long itemPecaId,
        String observacao
) {

    public static MovimentacaoResponse de(MovimentacaoEstoque m) {
        return new MovimentacaoResponse(m.getId(), m.getPeca().getId(), m.getPeca().getCodigo(), m.getTipo(),
                m.getQuantidade(), m.getSaldoAnterior(), m.getSaldoPosterior(), m.getData(),
                m.getUsuario().getNome(), m.getItemPecaId(), m.getObservacao());
    }
}
