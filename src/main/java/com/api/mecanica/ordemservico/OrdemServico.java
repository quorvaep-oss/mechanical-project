package com.api.mecanica.ordemservico;

import com.api.mecanica.cliente.Cliente;
import com.api.mecanica.ordemservico.orcamento.Orcamento;
import com.api.mecanica.shared.exception.RegraNegocioException;
import com.api.mecanica.shared.model.BaseEntity;
import com.api.mecanica.usuario.Usuario;
import com.api.mecanica.veiculo.Veiculo;
import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "ordem_servico")
public class OrdemServico extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 12, unique = true)
    private String numero;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_abertura_id", nullable = false)
    private Usuario usuarioAbertura;

    @Setter(AccessLevel.NONE)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private StatusOS status = StatusOS.ABERTA;

    @Column(name = "queixa_cliente", nullable = false, length = 1000)
    private String queixaCliente;

    @Column(length = 2000)
    private String diagnostico;

    @Column(name = "data_abertura", nullable = false)
    private LocalDateTime dataAbertura;

    @Column(name = "data_previsao")
    private LocalDateTime dataPrevisao;

    @Column(name = "data_inicio_execucao")
    private LocalDateTime dataInicioExecucao;

    @Column(name = "data_conclusao")
    private LocalDateTime dataConclusao;

    @Column(name = "data_faturamento")
    private LocalDateTime dataFaturamento;

    @Column(name = "data_entrega")
    private LocalDateTime dataEntrega;

    @Column(name = "data_cancelamento")
    private LocalDateTime dataCancelamento;

    @Column(name = "motivo_cancelamento")
    private String motivoCancelamento;

    @Column(name = "valor_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal valorTotal = BigDecimal.ZERO;

    @OneToMany(mappedBy = "ordemServico", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrdemServicoVeiculo> veiculos = new ArrayList<>();

    @OrderBy("id ASC")
    @OneToMany(mappedBy = "ordemServico", cascade = CascadeType.ALL)
    private List<Orcamento> orcamentos = new ArrayList<>();

    public OrdemServicoVeiculo adicionarVeiculo(Veiculo veiculo, Long kmEntrada,
                                                NivelCombustivel combustivel, String avarias) {
        OrdemServicoVeiculo osv = new OrdemServicoVeiculo(this, veiculo, kmEntrada, combustivel, avarias);
        veiculos.add(osv);
        return osv;
    }

    public Orcamento adicionarOrcamento(Orcamento orcamento) {
        orcamentos.add(orcamento);
        return orcamento;
    }

    /** O valor da OS é a soma dos itens aprovados de todos os orçamentos. */
    public void recalcularTotal() {
        this.valorTotal = orcamentos.stream()
                .filter(o -> o.getStatus().comItensAprovados())
                .map(Orcamento::getValorAprovado)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public OrdemServicoVeiculo buscarUnidade(Long osVeiculoId) {
        return veiculos.stream()
                .filter(v -> v.getId().equals(osVeiculoId))
                .findFirst()
                .orElseThrow(() -> new RegraNegocioException(
                        "A unidade " + osVeiculoId + " não pertence à OS " + numero));
    }

    public boolean contemVeiculo(Long veiculoId) {
        return veiculos.stream().anyMatch(v -> v.getVeiculo().getId().equals(veiculoId));
    }

    /**
     * Único ponto que muda o status. Valida a transição e registra as datas do ciclo de vida.
     */
    public void alterarStatus(StatusOS novo) {
        if (!status.podeIrPara(novo)) {
            throw new RegraNegocioException("A OS " + numero + " não pode passar de " + status + " para " + novo
                    + ". Próximos status possíveis: " + status.proximosPossiveis());
        }
        LocalDateTime agora = LocalDateTime.now();
        switch (novo) {
            case EM_EXECUCAO -> {
                if (dataInicioExecucao == null) {
                    dataInicioExecucao = agora;
                }
            }
            case CONCLUIDA -> dataConclusao = agora;
            case FATURADA -> dataFaturamento = agora;
            case ENTREGUE -> dataEntrega = agora;
            case CANCELADA -> dataCancelamento = agora;
            default -> {
                // sem data específica
            }
        }
        this.status = novo;
    }

    /** True se algum serviço já começou a ser executado (usado após aprovar orçamento complementar). */
    public boolean execucaoIniciada() {
        return dataInicioExecucao != null;
    }

    public void exigirStatus(StatusOS... permitidos) {
        for (StatusOS permitido : permitidos) {
            if (status == permitido) {
                return;
            }
        }
        throw new RegraNegocioException("Operação não permitida com a OS " + numero + " em " + status);
    }
}
