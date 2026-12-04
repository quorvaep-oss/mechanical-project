package com.api.mecanica.ordemservico;

import com.api.mecanica.ordemservico.orcamento.ItemPeca;
import com.api.mecanica.ordemservico.orcamento.ItemServico;
import com.api.mecanica.ordemservico.orcamento.Orcamento;
import com.api.mecanica.shared.exception.RegraNegocioException;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static com.api.mecanica.ordemservico.OrdemServicoFixtures.itemPeca;
import static com.api.mecanica.ordemservico.OrdemServicoFixtures.itemServico;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrdemServicoTest {

    @Test
    void transicaoInvalidaLancaErroComProximosPossiveis() {
        OrdemServico os = OrdemServicoFixtures.os();

        assertThatThrownBy(() -> os.alterarStatus(StatusOS.CONCLUIDA))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("EM_DIAGNOSTICO");
        assertThat(os.getStatus()).isEqualTo(StatusOS.ABERTA);
    }

    @Test
    void registraDatasDoCicloDeVida() {
        OrdemServico os = OrdemServicoFixtures.osEm(StatusOS.EM_EXECUCAO);
        assertThat(os.getDataInicioExecucao()).isNotNull();
        assertThat(os.execucaoIniciada()).isTrue();

        os.alterarStatus(StatusOS.CANCELADA);
        assertThat(os.getDataCancelamento()).isNotNull();
    }

    @Test
    void naoConcluiComServicoPendenteOuPecaNaoAplicada() {
        OrdemServico os = OrdemServicoFixtures.osEm(StatusOS.EM_DIAGNOSTICO);
        Orcamento orcamento = OrdemServicoFixtures.orcamento(os);
        ItemServico servico = itemServico(1L, "200");
        ItemPeca peca = itemPeca(2L, "1", "50");
        orcamento.adicionar(servico);
        orcamento.adicionar(peca);
        orcamento.enviar();
        orcamento.responder(Set.of(1L), Set.of(2L));

        assertThat(os.pendenciasParaConclusao()).hasSize(2);

        servico.iniciar();
        servico.concluir();
        peca.aplicar();

        assertThat(os.pendenciasParaConclusao()).isEmpty();
    }

    @Test
    void itemReprovadoNaoGeraPendencia() {
        OrdemServico os = OrdemServicoFixtures.osEm(StatusOS.EM_DIAGNOSTICO);
        Orcamento orcamento = OrdemServicoFixtures.orcamento(os);
        orcamento.adicionar(itemServico(1L, "200"));
        orcamento.enviar();
        orcamento.responder(Set.of(), Set.of());

        assertThat(os.pendenciasParaConclusao()).isEmpty();
    }

    @Test
    void servicoNaoAprovadoNaoPodeSerIniciado() {
        ItemServico item = itemServico(1L, "100");
        assertThatThrownBy(item::iniciar).isInstanceOf(RegraNegocioException.class);
    }
}
