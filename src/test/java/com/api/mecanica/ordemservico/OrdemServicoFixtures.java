package com.api.mecanica.ordemservico;

import com.api.mecanica.catalogo.Servico;
import com.api.mecanica.estoque.Peca;
import com.api.mecanica.ordemservico.orcamento.ItemPeca;
import com.api.mecanica.ordemservico.orcamento.ItemServico;
import com.api.mecanica.ordemservico.orcamento.Orcamento;
import com.api.mecanica.ordemservico.orcamento.TipoOrcamento;

import java.math.BigDecimal;
import java.util.List;

/** Objetos de domínio prontos para os testes unitários (sem banco). */
final class OrdemServicoFixtures {

    private OrdemServicoFixtures() {
    }

    static OrdemServico os() {
        OrdemServico os = new OrdemServico();
        os.setNumero("2026-000001");
        return os;
    }

    /** Leva a OS pelo caminho feliz até o status desejado. */
    static OrdemServico osEm(StatusOS destino) {
        OrdemServico os = os();
        List<StatusOS> caminho = List.of(StatusOS.EM_DIAGNOSTICO, StatusOS.AGUARDANDO_APROVACAO, StatusOS.APROVADA,
                StatusOS.EM_EXECUCAO, StatusOS.CONCLUIDA, StatusOS.FATURADA, StatusOS.ENTREGUE);
        for (StatusOS status : caminho) {
            if (os.getStatus() == destino) {
                break;
            }
            os.alterarStatus(status);
        }
        return os;
    }

    static Orcamento orcamento(OrdemServico os) {
        Orcamento orcamento = new Orcamento(os, TipoOrcamento.INICIAL, null);
        os.adicionarOrcamento(orcamento);
        return orcamento;
    }

    static ItemServico itemServico(long id, String valor) {
        Servico servico = new Servico();
        servico.setDescricao("Troca de lonas");
        ItemServico item = new ItemServico();
        item.setId(id);
        item.setServico(servico);
        item.setDescricao("Troca de lonas - eixo " + id);
        item.setHorasEstimadas(BigDecimal.ONE);
        item.setValor(new BigDecimal(valor));
        return item;
    }

    static ItemPeca itemPeca(long id, String quantidade, String valorUnitario) {
        Peca peca = new Peca();
        peca.setCodigo("PECA-" + id);
        ItemPeca item = new ItemPeca();
        item.setId(id);
        item.setPeca(peca);
        item.setQuantidade(new BigDecimal(quantidade));
        item.setValorUnitario(new BigDecimal(valorUnitario));
        return item;
    }
}
