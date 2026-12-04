package com.api.mecanica.ordemservico;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Máquina de estados da OS.
 *
 * <pre>
 * ABERTA -> EM_DIAGNOSTICO -> AGUARDANDO_APROVACAO -> APROVADA -> EM_EXECUCAO <-> AGUARDANDO_PECA
 *                                    ^      |                          |
 *                                    |      +-- (reprovado) -> EM_DIAGNOSTICO
 *                                    +---- (orçamento complementar) ---+
 * EM_EXECUCAO -> CONCLUIDA -> FATURADA -> ENTREGUE
 * CANCELADA: a partir de qualquer status antes de FATURADA
 * </pre>
 */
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
    public static final Set<StatusOS> ENCERRADOS = Collections.unmodifiableSet(EnumSet.of(ENTREGUE, CANCELADA));

    /**
     * Status que podem ser definidos direto pelo endpoint PATCH /status.
     * Os demais só mudam por operações próprias (enviar orçamento, aprovar, concluir, pagar, cancelar...).
     */
    public static final Set<StatusOS> MANUAIS =
            Collections.unmodifiableSet(EnumSet.of(EM_DIAGNOSTICO, EM_EXECUCAO, AGUARDANDO_PECA));

    private static final Map<StatusOS, Set<StatusOS>> TRANSICOES = new EnumMap<>(StatusOS.class);

    static {
        TRANSICOES.put(ABERTA, EnumSet.of(EM_DIAGNOSTICO, CANCELADA));
        TRANSICOES.put(EM_DIAGNOSTICO, EnumSet.of(AGUARDANDO_APROVACAO, CANCELADA));
        TRANSICOES.put(AGUARDANDO_APROVACAO, EnumSet.of(APROVADA, EM_EXECUCAO, AGUARDANDO_PECA, EM_DIAGNOSTICO,
                CANCELADA));
        TRANSICOES.put(APROVADA, EnumSet.of(EM_EXECUCAO, AGUARDANDO_APROVACAO, CANCELADA));
        TRANSICOES.put(EM_EXECUCAO, EnumSet.of(AGUARDANDO_PECA, AGUARDANDO_APROVACAO, CONCLUIDA, CANCELADA));
        TRANSICOES.put(AGUARDANDO_PECA, EnumSet.of(EM_EXECUCAO, AGUARDANDO_APROVACAO, CANCELADA));
        TRANSICOES.put(CONCLUIDA, EnumSet.of(FATURADA, CANCELADA));
        TRANSICOES.put(FATURADA, EnumSet.of(ENTREGUE));
        TRANSICOES.put(ENTREGUE, EnumSet.noneOf(StatusOS.class));
        TRANSICOES.put(CANCELADA, EnumSet.noneOf(StatusOS.class));
    }

    public boolean podeIrPara(StatusOS destino) {
        return destino != null && TRANSICOES.get(this).contains(destino);
    }

    public Set<StatusOS> proximosPossiveis() {
        return Collections.unmodifiableSet(TRANSICOES.get(this));
    }

    public boolean encerrada() {
        return ENCERRADOS.contains(this);
    }

    /** Fase em que o serviço já foi aprovado e está sendo (ou pode ser) executado. */
    public boolean emExecucao() {
        return this == APROVADA || this == EM_EXECUCAO || this == AGUARDANDO_PECA;
    }
}
