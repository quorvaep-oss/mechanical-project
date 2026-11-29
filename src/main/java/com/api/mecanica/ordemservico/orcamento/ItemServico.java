package com.api.mecanica.ordemservico.orcamento;

import com.api.mecanica.catalogo.Servico;
import com.api.mecanica.ordemservico.OrdemServicoVeiculo;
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
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "item_servico")
public class ItemServico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "orcamento_id", nullable = false)
    private Orcamento orcamento;

    /** Unidade (placa) onde o serviço é feito. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "os_veiculo_id", nullable = false)
    private OrdemServicoVeiculo osVeiculo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "servico_id", nullable = false)
    private Servico servico;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mecanico_id")
    private Usuario mecanico;

    /** Cópia da descrição do catálogo (pode ser detalhada, ex.: "Troca de lonas - 2º eixo"). */
    @Column(nullable = false, length = 150)
    private String descricao;

    @Column(name = "horas_estimadas", nullable = false, precision = 5, scale = 2)
    private BigDecimal horasEstimadas;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    /** null = ainda sem resposta do cliente. */
    private Boolean aprovado;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private StatusItem status = StatusItem.PENDENTE;

    @Column(name = "data_inicio")
    private LocalDateTime dataInicio;

    @Column(name = "data_conclusao")
    private LocalDateTime dataConclusao;

    public boolean isAprovado() {
        return Boolean.TRUE.equals(aprovado);
    }
}
