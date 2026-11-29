package com.api.mecanica.ordemservico;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;

class StatusOSTest {

    @ParameterizedTest
    @CsvSource({
            "ABERTA, EM_DIAGNOSTICO",
            "EM_DIAGNOSTICO, AGUARDANDO_APROVACAO",
            "AGUARDANDO_APROVACAO, APROVADA",
            "AGUARDANDO_APROVACAO, EM_DIAGNOSTICO",
            "APROVADA, EM_EXECUCAO",
            "EM_EXECUCAO, AGUARDANDO_PECA",
            "AGUARDANDO_PECA, EM_EXECUCAO",
            "EM_EXECUCAO, AGUARDANDO_APROVACAO",
            "EM_EXECUCAO, CONCLUIDA",
            "CONCLUIDA, FATURADA",
            "FATURADA, ENTREGUE"
    })
    void transicoesValidas(StatusOS origem, StatusOS destino) {
        assertThat(origem.podeIrPara(destino)).isTrue();
    }

    @ParameterizedTest
    @CsvSource({
            "ABERTA, APROVADA",
            "ABERTA, CONCLUIDA",
            "EM_DIAGNOSTICO, EM_EXECUCAO",
            "APROVADA, CONCLUIDA",
            "CONCLUIDA, EM_EXECUCAO",
            "FATURADA, CANCELADA",
            "ENTREGUE, ABERTA",
            "CANCELADA, ABERTA"
    })
    void transicoesInvalidas(StatusOS origem, StatusOS destino) {
        assertThat(origem.podeIrPara(destino)).isFalse();
    }

    @ParameterizedTest
    @EnumSource(value = StatusOS.class, names = {"ABERTA", "EM_DIAGNOSTICO", "AGUARDANDO_APROVACAO", "APROVADA",
            "EM_EXECUCAO", "AGUARDANDO_PECA", "CONCLUIDA"})
    void podeCancelarAntesDeFaturar(StatusOS status) {
        assertThat(status.podeIrPara(StatusOS.CANCELADA)).isTrue();
    }

    @Test
    void statusEncerradosNaoTemProximos() {
        assertThat(StatusOS.ENTREGUE.proximosPossiveis()).isEmpty();
        assertThat(StatusOS.CANCELADA.proximosPossiveis()).isEmpty();
        assertThat(StatusOS.ENTREGUE.encerrada()).isTrue();
        assertThat(StatusOS.FATURADA.encerrada()).isFalse();
    }

    @Test
    void nuncaPermiteVoltarParaAberta() {
        for (StatusOS status : StatusOS.values()) {
            assertThat(status.podeIrPara(StatusOS.ABERTA)).as("%s -> ABERTA", status).isFalse();
        }
    }
}
