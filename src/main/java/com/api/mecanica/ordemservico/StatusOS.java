package com.api.mecanica.ordemservico;

import java.util.EnumSet;
import java.util.Set;

public enum StatusOS {
    ABERTA,
    EM_DIAGNOSTICO,
    AGUARDANDO_APROVACAO,
    APROVADA,
    EM_EXECUCAO,
    AGUARDANDO_PECA,
    CONCLUIDA,
    FATURADA,
    ENTREGUE,
    CANCELADA;

    /** Status em que a OS não ocupa mais o veículo. */
    public static final Set<StatusOS> ENCERRADOS = EnumSet.of(ENTREGUE, CANCELADA);

    public boolean encerrada() {
        return ENCERRADOS.contains(this);
    }
}
