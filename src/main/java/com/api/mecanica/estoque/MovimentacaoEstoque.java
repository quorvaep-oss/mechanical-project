package com.api.mecanica.estoque;

import com.api.mecanica.usuario.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Registro imutável de cada alteração no saldo de uma peça (extrato). */
@Getter
@NoArgsConstructor
@Entity
@Table(name = "movimentacao_estoque")
public class MovimentacaoEstoque {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "peca_id", nullable = false)
    private Peca peca;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoMovimentacao tipo;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal quantidade;

    @Column(name = "saldo_anterior", nullable = false, precision = 12, scale = 3)
    private BigDecimal saldoAnterior;

    @Column(name = "saldo_posterior", nullable = false, precision = 12, scale = 3)
    private BigDecimal saldoPosterior;

    @Column(nullable = false)
    private LocalDateTime data;

    private String observacao;

    /** Item de peça da OS que originou a baixa/estorno (null para entradas e ajustes). */
    @Column(name = "item_peca_id")
    private Long itemPecaId;

    public MovimentacaoEstoque(Peca peca, Usuario usuario, TipoMovimentacao tipo, BigDecimal quantidade,
                               BigDecimal saldoAnterior, Long itemPecaId, String observacao) {
        this.peca = peca;
        this.usuario = usuario;
        this.tipo = tipo;
        this.quantidade = quantidade;
        this.saldoAnterior = saldoAnterior;
        this.saldoPosterior = peca.getQuantidadeEstoque();
        this.itemPecaId = itemPecaId;
        this.observacao = observacao;
        this.data = LocalDateTime.now();
    }
}
