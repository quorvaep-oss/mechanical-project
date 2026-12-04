package com.api.mecanica.veiculo.composicao;

import org.junit.jupiter.api.Test;

import java.util.List;

import static com.api.mecanica.veiculo.TipoVeiculo.CAVALO_MECANICO;
import static com.api.mecanica.veiculo.TipoVeiculo.DOLLY;
import static com.api.mecanica.veiculo.TipoVeiculo.RIGIDO;
import static com.api.mecanica.veiculo.TipoVeiculo.SEMIRREBOQUE;
import static org.assertj.core.api.Assertions.assertThat;

class TipoComposicaoTest {

    @Test
    void bitremValido() {
        assertThat(TipoComposicao.BITREM.validar(List.of(CAVALO_MECANICO, SEMIRREBOQUE, SEMIRREBOQUE))).isNull();
    }

    @Test
    void rodotremPrecisaDeDollyNoMeio() {
        assertThat(TipoComposicao.RODOTREM.validar(List.of(CAVALO_MECANICO, SEMIRREBOQUE, DOLLY, SEMIRREBOQUE)))
                .isNull();
        assertThat(TipoComposicao.RODOTREM.validar(List.of(CAVALO_MECANICO, SEMIRREBOQUE, SEMIRREBOQUE)))
                .isNotNull();
    }

    @Test
    void posicaoUmDeveSerCavalo() {
        assertThat(TipoComposicao.CARRETA.validar(List.of(SEMIRREBOQUE, CAVALO_MECANICO)))
                .contains("posição 1");
    }

    @Test
    void precisaDePeloMenosDuasUnidades() {
        assertThat(TipoComposicao.OUTRA.validar(List.of(CAVALO_MECANICO))).isNotNull();
    }

    @Test
    void outraAceitaSomenteImplementosAposOCavalo() {
        assertThat(TipoComposicao.OUTRA.validar(List.of(CAVALO_MECANICO, SEMIRREBOQUE, DOLLY))).isNull();
        assertThat(TipoComposicao.OUTRA.validar(List.of(CAVALO_MECANICO, RIGIDO))).isNotNull();
    }
}
