package com.api.mecanica.ordemservico.orcamento.dto;

import com.api.mecanica.ordemservico.orcamento.ItemPeca;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ItemPecaResponse(
        Long id,
        Long osVeiculoId,
        String placa,
        Long pecaId,
        String codigo,
        String descricao,
        BigDecimal quantidade,
        BigDecimal valorUnitario,
        BigDecimal valorTotal,
        Boolean aprovado,
        boolean aplicado,
        LocalDateTime dataAplicacao
) {

    public static ItemPecaResponse de(ItemPeca i) {
        return new ItemPecaResponse(i.getId(), i.getOsVeiculo().getId(), i.getOsVeiculo().getVeiculo().getPlaca(),
                i.getPeca().getId(), i.getPeca().getCodigo(), i.getPeca().getDescricao(), i.getQuantidade(),
                i.getValorUnitario(), i.getValorTotal(), i.getAprovado(), i.isAplicado(), i.getDataAplicacao());
    }
}
