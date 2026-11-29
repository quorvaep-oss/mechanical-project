package com.api.mecanica.ordemservico;

import com.api.mecanica.veiculo.Veiculo;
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
import lombok.Setter;

/**
 * Unidade (cavalo, semirreboque, rígido...) atendida numa OS, com os dados do check-in.
 * Os itens de serviço e peça apontam para cá: assim o histórico fica por placa.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "ordem_servico_veiculo")
public class OrdemServicoVeiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ordem_servico_id", nullable = false)
    private OrdemServico ordemServico;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "veiculo_id", nullable = false)
    private Veiculo veiculo;

    @Column(name = "km_entrada")
    private Long kmEntrada;

    @Enumerated(EnumType.STRING)
    @Column(name = "nivel_combustivel", length = 15)
    private NivelCombustivel nivelCombustivel;

    @Column(length = 1000)
    private String avarias;

    public OrdemServicoVeiculo(OrdemServico ordemServico, Veiculo veiculo, Long kmEntrada,
                               NivelCombustivel nivelCombustivel, String avarias) {
        this.ordemServico = ordemServico;
        this.veiculo = veiculo;
        this.kmEntrada = kmEntrada;
        this.nivelCombustivel = nivelCombustivel;
        this.avarias = avarias;
    }
}
