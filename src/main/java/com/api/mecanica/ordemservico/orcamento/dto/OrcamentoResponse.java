package com.api.mecanica.ordemservico.orcamento.dto;

import com.api.mecanica.ordemservico.orcamento.Orcamento;
import com.api.mecanica.ordemservico.orcamento.StatusOrcamento;
import com.api.mecanica.ordemservico.orcamento.TipoOrcamento;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrcamentoResponse(
        Long id,
        Long ordemServicoId,
        TipoOrcamento tipo,
        StatusOrcamento status,
        String observacao,
        LocalDateTime dataEnvio,
        LocalDateTime dataResposta,
        BigDecimal valorTotal,
        BigDecimal valorAprovado,
        List<ItemServicoResponse> itensServico,
        List<ItemPecaResponse> itensPeca
) {

    public static OrcamentoResponse de(Orcamento o) {
        return new OrcamentoResponse(o.getId(), o.getOrdemServico().getId(), o.getTipo(), o.getStatus(),
                o.getObservacao(), o.getDataEnvio(), o.getDataResposta(), o.getValorTotal(), o.getValorAprovado(),
                o.getItensServico().stream().map(ItemServicoResponse::de).toList(),
                o.getItensPeca().stream().map(ItemPecaResponse::de).toList());
    }
}
