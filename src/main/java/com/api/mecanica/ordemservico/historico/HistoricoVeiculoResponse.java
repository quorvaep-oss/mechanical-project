package com.api.mecanica.ordemservico.historico;

import com.api.mecanica.ordemservico.StatusOS;
import com.api.mecanica.ordemservico.orcamento.StatusItem;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Uma passagem do veículo pela oficina: a OS e o que foi feito naquela placa. */
public record HistoricoVeiculoResponse(
        Long ordemServicoId,
        String numero,
        StatusOS status,
        LocalDateTime dataAbertura,
        LocalDateTime dataConclusao,
        Long kmEntrada,
        String queixaCliente,
        List<Servico> servicos,
        List<Peca> pecas
) {

    public record Servico(String descricao, StatusItem status, String mecanico, LocalDateTime dataConclusao) {
    }

    public record Peca(String codigo, String descricao, BigDecimal quantidade, boolean aplicada,
                       LocalDateTime dataAplicacao) {
    }
}
