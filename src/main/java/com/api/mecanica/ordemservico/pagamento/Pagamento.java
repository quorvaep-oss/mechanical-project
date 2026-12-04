package com.api.mecanica.ordemservico.pagamento;

import com.api.mecanica.ordemservico.OrdemServico;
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

@Getter
@NoArgsConstructor
@Entity
@Table(name = "pagamento")
public class Pagamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ordem_servico_id", nullable = false)
    private OrdemServico ordemServico;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FormaPagamento forma;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    @Column(nullable = false)
    private Integer parcelas;

    @Column(name = "data_pagamento", nullable = false)
    private LocalDateTime dataPagamento;

    private String observacao;

    public Pagamento(OrdemServico ordemServico, Usuario usuario, FormaPagamento forma, BigDecimal valor,
                     Integer parcelas, String observacao) {
        this.ordemServico = ordemServico;
        this.usuario = usuario;
        this.forma = forma;
        this.valor = valor;
        this.parcelas = parcelas;
        this.observacao = observacao;
        this.dataPagamento = LocalDateTime.now();
    }
}
