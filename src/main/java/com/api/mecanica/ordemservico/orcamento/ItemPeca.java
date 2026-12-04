package com.api.mecanica.ordemservico.orcamento;

import com.api.mecanica.estoque.Peca;
import com.api.mecanica.ordemservico.OrdemServicoVeiculo;
import com.api.mecanica.shared.exception.RegraNegocioException;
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
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "item_peca")
public class ItemPeca {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "orcamento_id", nullable = false)
    private Orcamento orcamento;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "os_veiculo_id", nullable = false)
    private OrdemServicoVeiculo osVeiculo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "peca_id", nullable = false)
    private Peca peca;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal quantidade;

    @Column(name = "valor_unitario", nullable = false, precision = 12, scale = 2)
    private BigDecimal valorUnitario;

    /** null = ainda sem resposta do cliente. */
    private Boolean aprovado;

    /** Peça já baixada do estoque e aplicada no veículo. */
    @Column(nullable = false)
    private boolean aplicado = false;

    @Column(name = "data_aplicacao")
    private LocalDateTime dataAplicacao;

    public BigDecimal getValorTotal() {
        return quantidade.multiply(valorUnitario).setScale(2, RoundingMode.HALF_EVEN);
    }

    public boolean isAprovado() {
        return Boolean.TRUE.equals(aprovado);
    }

    public void aplicar() {
        if (!isAprovado()) {
            throw new RegraNegocioException("A peça " + peca.getCodigo() + " não foi aprovada pelo cliente");
        }
        if (aplicado) {
            throw new RegraNegocioException("A peça " + peca.getCodigo() + " já foi aplicada neste item");
        }
        this.aplicado = true;
        this.dataAplicacao = LocalDateTime.now();
    }

    /** Desfaz a aplicação (a peça volta ao estoque pelo estorno). */
    public void desfazerAplicacao() {
        this.aplicado = false;
        this.dataAplicacao = null;
    }
}
