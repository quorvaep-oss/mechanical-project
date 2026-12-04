package com.api.mecanica.veiculo;

import com.api.mecanica.shared.exception.RegraNegocioException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class VeiculoTest {

    @Test
    void hodometroSoAndaParaFrente() {
        Veiculo veiculo = new Veiculo();
        veiculo.setPlaca("ABC1D23");
        veiculo.atualizarKm(150_000L);
        veiculo.atualizarKm(150_500L);

        assertThat(veiculo.getKmAtual()).isEqualTo(150_500L);
        assertThatThrownBy(() -> veiculo.atualizarKm(149_000L))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("menor que a atual");
    }

    @Test
    void kmNuloNaoAlteraNada() {
        Veiculo veiculo = new Veiculo();
        veiculo.atualizarKm(10L);
        veiculo.atualizarKm(null);

        assertThat(veiculo.getKmAtual()).isEqualTo(10L);
    }
}
