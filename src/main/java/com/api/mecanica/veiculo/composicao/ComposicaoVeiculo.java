package com.api.mecanica.veiculo.composicao;

import com.api.mecanica.veiculo.Veiculo;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Unidade (veículo) em uma posição da composição. */
@Getter
@NoArgsConstructor
@Entity
@Table(name = "composicao_veiculo")
public class ComposicaoVeiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "composicao_id", nullable = false)
    private Composicao composicao;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "veiculo_id", nullable = false)
    private Veiculo veiculo;

    @Column(nullable = false)
    private Integer posicao;

    public ComposicaoVeiculo(Composicao composicao, Veiculo veiculo, Integer posicao) {
        this.composicao = composicao;
        this.veiculo = veiculo;
        this.posicao = posicao;
    }
}
