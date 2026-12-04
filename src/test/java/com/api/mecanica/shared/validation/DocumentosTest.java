package com.api.mecanica.shared.validation;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class DocumentosTest {

    @ParameterizedTest
    @ValueSource(strings = {"529.982.247-25", "52998224725"})
    void cpfValido(String cpf) {
        assertThat(Documentos.cpfValido(cpf)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"529.982.247-24", "111.111.111-11", "123", ""})
    void cpfInvalido(String cpf) {
        assertThat(Documentos.cpfValido(cpf)).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = {"11.222.333/0001-81", "11222333000181", "12.ABC.345/01DE-35"})
    void cnpjValidoInclusiveAlfanumerico(String cnpj) {
        assertThat(Documentos.cnpjValido(cnpj)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"11.222.333/0001-82", "00000000000000", "12ABC34501DE36"})
    void cnpjInvalido(String cnpj) {
        assertThat(Documentos.cnpjValido(cnpj)).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = {"12.abc.345/01de-35"})
    void normalizaParaMaiusculasSemPontuacao(String cnpj) {
        assertThat(Documentos.normalizar(cnpj)).isEqualTo("12ABC34501DE35");
    }
}
