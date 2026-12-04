package com.api.mecanica.ordemservico.execucao.dto;

import com.api.mecanica.ordemservico.StatusOS;
import com.api.mecanica.ordemservico.orcamento.ItemServico;
import com.api.mecanica.ordemservico.orcamento.StatusItem;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Item de serviço visto pela oficina (fila do mecânico). */
public record ItemExecucaoResponse(
        Long itemId,
        Long ordemServicoId,
        String ordemServicoNumero,
        StatusOS ordemServicoStatus,
        String placa,
        String descricao,
        BigDecimal horasEstimadas,
        StatusItem status,
        Long mecanicoId,
        String mecanicoNome,
        LocalDateTime dataInicio,
        LocalDateTime dataConclusao
) {

    public static ItemExecucaoResponse de(ItemServico i) {
        var os = i.getOrcamento().getOrdemServico();
        var mecanico = i.getMecanico();
        return new ItemExecucaoResponse(i.getId(), os.getId(), os.getNumero(), os.getStatus(),
                i.getOsVeiculo().getVeiculo().getPlaca(), i.getDescricao(), i.getHorasEstimadas(), i.getStatus(),
                mecanico == null ? null : mecanico.getId(), mecanico == null ? null : mecanico.getNome(),
                i.getDataInicio(), i.getDataConclusao());
    }
}
