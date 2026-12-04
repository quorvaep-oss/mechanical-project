package com.api.mecanica.veiculo.composicao;

import com.api.mecanica.veiculo.TipoVeiculo;

import java.util.List;

import static com.api.mecanica.veiculo.TipoVeiculo.CAVALO_MECANICO;
import static com.api.mecanica.veiculo.TipoVeiculo.DOLLY;
import static com.api.mecanica.veiculo.TipoVeiculo.SEMIRREBOQUE;

/**
 * Configurações de conjunto. Cada tipo define a sequência esperada de unidades
 * (posição 1 = cavalo). OUTRA aceita qualquer sequência cavalo + implementos.
 */
public enum TipoComposicao {

    CARRETA(List.of(CAVALO_MECANICO, SEMIRREBOQUE)),
    VANDERLEIA(List.of(CAVALO_MECANICO, SEMIRREBOQUE)),
    BITREM(List.of(CAVALO_MECANICO, SEMIRREBOQUE, SEMIRREBOQUE)),
    RODOTREM(List.of(CAVALO_MECANICO, SEMIRREBOQUE, DOLLY, SEMIRREBOQUE)),
    OUTRA(null);

    private final List<TipoVeiculo> estrutura;

    TipoComposicao(List<TipoVeiculo> estrutura) {
        this.estrutura = estrutura;
    }

    /**
     * Verifica se a sequência de tipos (em ordem de posição) forma este conjunto.
     * @return mensagem de erro, ou null se estiver válida
     */
    public String validar(List<TipoVeiculo> sequencia) {
        if (sequencia == null || sequencia.size() < 2) {
            return "Uma composição precisa de pelo menos 2 unidades (cavalo + implemento)";
        }
        if (sequencia.getFirst() != CAVALO_MECANICO) {
            return "A posição 1 da composição deve ser um cavalo mecânico";
        }
        if (estrutura != null) {
            return estrutura.equals(sequencia)
                    ? null
                    : "Um " + name() + " deve ser formado por " + estrutura + ", recebido " + sequencia;
        }
        boolean restoSaoImplementos = sequencia.stream().skip(1).allMatch(TipoVeiculo::implemento);
        return restoSaoImplementos ? null : "Após o cavalo só podem vir implementos (semirreboque, reboque ou dolly)";
    }
}
