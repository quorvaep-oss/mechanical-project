package com.api.mecanica.veiculo;

/**
 * Tipo da unidade. Cavalo mecânico e implementos têm placa e documento próprios;
 * o caminhão rígido (3/4, toco, truck) é uma unidade só.
 */
public enum TipoVeiculo {
    CAVALO_MECANICO,
    SEMIRREBOQUE,
    REBOQUE,
    DOLLY,
    RIGIDO;

    /** Tem motor (e hodômetro). */
    public boolean motorizado() {
        return this == CAVALO_MECANICO || this == RIGIDO;
    }

    /** Pode ser engatado numa composição atrás do cavalo. */
    public boolean implemento() {
        return this == SEMIRREBOQUE || this == REBOQUE || this == DOLLY;
    }
}
