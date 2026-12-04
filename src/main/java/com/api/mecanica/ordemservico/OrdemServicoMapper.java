package com.api.mecanica.ordemservico;

import com.api.mecanica.ordemservico.dto.OrdemServicoResponse;
import com.api.mecanica.ordemservico.dto.OsVeiculoResponse;
import com.api.mecanica.ordemservico.orcamento.dto.OrcamentoResponse;
import com.api.mecanica.ordemservico.pagamento.dto.PagamentoResponse;

/** Monta o detalhe da OS. Deve ser chamado dentro de uma transação (relacionamentos LAZY). */
public final class OrdemServicoMapper {

    private OrdemServicoMapper() {
    }

    public static OrdemServicoResponse detalhe(OrdemServico os) {
        return new OrdemServicoResponse(
                os.getId(),
                os.getNumero(),
                os.getStatus(),
                os.getCliente().getId(),
                os.getCliente().getNome(),
                os.getUsuarioAbertura().getNome(),
                os.getQueixaCliente(),
                os.getDiagnostico(),
                os.getDataAbertura(),
                os.getDataPrevisao(),
                os.getDataInicioExecucao(),
                os.getDataConclusao(),
                os.getDataFaturamento(),
                os.getDataEntrega(),
                os.getDataCancelamento(),
                os.getMotivoCancelamento(),
                os.getValorTotal(),
                os.getTotalPago(),
                os.getSaldoAPagar(),
                os.getVeiculos().stream().map(OsVeiculoResponse::de).toList(),
                os.getOrcamentos().stream().map(OrcamentoResponse::de).toList(),
                os.getPagamentos().stream().map(PagamentoResponse::de).toList()
        );
    }
}
