package com.api.mecanica.ordemservico.orcamento;

import com.api.mecanica.catalogo.Servico;
import com.api.mecanica.ordemservico.OrdemServicoVeiculo;
import com.api.mecanica.shared.exception.RegraNegocioException;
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

    public void atribuir(Usuario mecanico) {
        exigirAprovado();
        if (status == StatusItem.CONCLUIDO) {
            throw new RegraNegocioException("O serviço \"" + descricao + "\" já foi concluído");
        }
        this.mecanico = mecanico;
    }

    public void iniciar() {
        exigirAprovado();
        if (status != StatusItem.PENDENTE) {
            throw new RegraNegocioException("O serviço \"" + descricao + "\" já está " + status);
        }
        this.status = StatusItem.EM_EXECUCAO;
        this.dataInicio = LocalDateTime.now();
    }

    public void concluir() {
        if (status != StatusItem.EM_EXECUCAO) {
            throw new RegraNegocioException("Só é possível concluir um serviço em execução (atual: " + status + ")");
        }
        this.status = StatusItem.CONCLUIDO;
        this.dataConclusao = LocalDateTime.now();
    }

    public boolean executadoPor(Long usuarioId) {
        return mecanico != null && mecanico.getId().equals(usuarioId);
    }

    private void exigirAprovado() {
        if (!isAprovado()) {
            throw new RegraNegocioException("O serviço \"" + descricao + "\" não foi aprovado pelo cliente");
        }
    }
}
