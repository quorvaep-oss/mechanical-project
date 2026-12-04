package com.api.mecanica.ordemservico;

import com.api.mecanica.ordemservico.orcamento.Orcamento;
import com.api.mecanica.ordemservico.orcamento.StatusOrcamento;
import com.api.mecanica.shared.exception.RegraNegocioException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static com.api.mecanica.ordemservico.OrdemServicoFixtures.itemPeca;
import static com.api.mecanica.ordemservico.OrdemServicoFixtures.itemServico;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrcamentoTest {

    private OrdemServico os;
    private Orcamento orcamento;

    @BeforeEach
    void setUp() {
        os = OrdemServicoFixtures.osEm(StatusOS.EM_DIAGNOSTICO);
        orcamento = OrdemServicoFixtures.orcamento(os);
        orcamento.adicionar(itemServico(1L, "300.00"));        // serviço R$ 300
        orcamento.adicionar(itemPeca(10L, "4", "125.50"));     // 4 x R$ 125,50 = R$ 502
    }

    @Test
    void calculaValorTotal() {
        assertThat(orcamento.getValorTotal()).isEqualByComparingTo("802.00");
    }

    @Test
    void naoEnviaOrcamentoVazio() {
        Orcamento vazio = OrdemServicoFixtures.orcamento(os);
        assertThatThrownBy(vazio::enviar).isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void naoPodeEditarDepoisDeEnviado() {
        orcamento.enviar();

        assertThat(orcamento.getStatus()).isEqualTo(StatusOrcamento.AGUARDANDO_APROVACAO);
        assertThatThrownBy(() -> orcamento.adicionar(itemServico(2L, "10")))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("RASCUNHO");
    }

    @Test
    void naoPodeResponderSemEnviar() {
        assertThatThrownBy(() -> orcamento.responder(Set.of(1L), Set.of()))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void aprovacaoTotal() {
        orcamento.enviar();
        orcamento.responder(Set.of(1L), Set.of(10L));

        assertThat(orcamento.getStatus()).isEqualTo(StatusOrcamento.APROVADO);
        assertThat(orcamento.getValorAprovado()).isEqualByComparingTo("802.00");
    }

    @Test
    void aprovacaoParcialAtualizaTotalDaOs() {
        orcamento.enviar();
        orcamento.responder(Set.of(1L), Set.of());
        os.recalcularTotal();

        assertThat(orcamento.getStatus()).isEqualTo(StatusOrcamento.APROVADO_PARCIAL);
        assertThat(os.getValorTotal()).isEqualByComparingTo("300.00");
    }

    @Test
    void reprovacaoTotal() {
        orcamento.enviar();
        orcamento.responder(Set.of(), Set.of());
        os.recalcularTotal();

        assertThat(orcamento.getStatus()).isEqualTo(StatusOrcamento.REPROVADO);
        assertThat(os.getValorTotal()).isEqualByComparingTo("0");
    }

    @Test
    void rejeitaIdDeItemDeOutroOrcamento() {
        orcamento.enviar();
        assertThatThrownBy(() -> orcamento.responder(Set.of(999L), Set.of()))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("999");
    }
}
