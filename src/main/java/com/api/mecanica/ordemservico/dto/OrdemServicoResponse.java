package com.api.mecanica.ordemservico.dto;

import com.api.mecanica.ordemservico.StatusOS;
import com.api.mecanica.ordemservico.orcamento.dto.OrcamentoResponse;
import com.api.mecanica.ordemservico.pagamento.dto.PagamentoResponse;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Detalhe completo da OS. Montado pelo OrdemServicoMapper. */
public record OrdemServicoResponse(
        Long id,
        String numero,
        StatusOS status,
        Long clienteId,
        String clienteNome,
        String abertaPor,
        String queixaCliente,
        String diagnostico,
        LocalDateTime dataAbertura,
        LocalDateTime dataPrevisao,
        LocalDateTime dataInicioExecucao,
        LocalDateTime dataConclusao,
        LocalDateTime dataFaturamento,
        LocalDateTime dataEntrega,
        LocalDateTime dataCancelamento,
        String motivoCancelamento,
        BigDecimal valorTotal,
        BigDecimal totalPago,
        BigDecimal saldoAPagar,
        List<OsVeiculoResponse> veiculos,
        List<OrcamentoResponse> orcamentos,
        List<PagamentoResponse> pagamentos
) {
}
