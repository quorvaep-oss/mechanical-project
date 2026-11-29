package com.api.mecanica.ordemservico.orcamento.dto;

import com.api.mecanica.ordemservico.orcamento.ItemServico;
import com.api.mecanica.ordemservico.orcamento.StatusItem;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ItemServicoResponse(
        Long id,
        Long osVeiculoId,
        String placa,
        Long servicoId,
        String descricao,
        BigDecimal horasEstimadas,
        BigDecimal valor,
        Boolean aprovado,
        StatusItem status,
        Long mecanicoId,
        String mecanicoNome,
        LocalDateTime dataInicio,
        LocalDateTime dataConclusao
) {

    public static ItemServicoResponse de(ItemServico i) {
        var mecanico = i.getMecanico();
        return new ItemServicoResponse(i.getId(), i.getOsVeiculo().getId(), i.getOsVeiculo().getVeiculo().getPlaca(),
                i.getServico().getId(), i.getDescricao(), i.getHorasEstimadas(), i.getValor(), i.getAprovado(),
                i.getStatus(), mecanico == null ? null : mecanico.getId(),
                mecanico == null ? null : mecanico.getNome(), i.getDataInicio(), i.getDataConclusao());
    }
}
