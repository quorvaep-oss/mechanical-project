package com.api.mecanica.estoque;

import com.api.mecanica.shared.exception.RegraNegocioException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PecaTest {

    private Peca peca;

    @BeforeEach
    void setUp() {
        peca = new Peca();
        peca.setCodigo("LONA-001");
        peca.setEstoqueMinimo(new BigDecimal("4"));
    }

    @Test
    void entradaESaidaAlteramOSaldo() {
        peca.entrada(new BigDecimal("10"));
        peca.saida(new BigDecimal("3.5"));

        assertThat(peca.getQuantidadeEstoque()).isEqualByComparingTo("6.5");
    }

    @Test
    void saidaMaiorQueOSaldoLancaErroESaldoNaoMuda() {
        peca.entrada(new BigDecimal("2"));

        assertThatThrownBy(() -> peca.saida(new BigDecimal("3")))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("Estoque insuficiente");
        assertThat(peca.getQuantidadeEstoque()).isEqualByComparingTo("2");
    }

    @Test
    void quantidadeDeveSerPositiva() {
        assertThatThrownBy(() -> peca.entrada(BigDecimal.ZERO)).isInstanceOf(RegraNegocioException.class);
        assertThatThrownBy(() -> peca.saida(new BigDecimal("-1"))).isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void ajusteNaoAceitaSaldoNegativo() {
        assertThatThrownBy(() -> peca.ajustar(new BigDecimal("-1"))).isInstanceOf(RegraNegocioException.class);

        peca.ajustar(new BigDecimal("7"));
        assertThat(peca.getQuantidadeEstoque()).isEqualByComparingTo("7");
    }

    @Test
    void indicaQuandoEstaAbaixoDoMinimo() {
        peca.entrada(new BigDecimal("3"));
        assertThat(peca.abaixoDoMinimo()).isTrue();

        peca.entrada(new BigDecimal("1"));
        assertThat(peca.abaixoDoMinimo()).isFalse();
    }
}
