package com.api.mecanica.estoque;

import com.api.mecanica.shared.exception.RegraNegocioException;
import com.api.mecanica.shared.model.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Peça do estoque. O saldo ({@code quantidadeEstoque}) NÃO tem setter público:
 * só muda pelos métodos de movimentação, chamados pelo EstoqueService.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "peca")
public class Peca extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 40, unique = true)
    private String codigo;

    @Column(nullable = false, length = 150)
    private String descricao;

    @Column(length = 60)
    private String marca;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 5)
    private UnidadeMedida unidade;

    @Column(name = "preco_custo", nullable = false, precision = 12, scale = 2)
    private BigDecimal precoCusto;

    @Column(name = "preco_venda", nullable = false, precision = 12, scale = 2)
    private BigDecimal precoVenda;

    @Setter(AccessLevel.NONE)
    @Column(name = "quantidade_estoque", nullable = false, precision = 12, scale = 3)
    private BigDecimal quantidadeEstoque = BigDecimal.ZERO;

    @Column(name = "estoque_minimo", nullable = false, precision = 12, scale = 3)
    private BigDecimal estoqueMinimo = BigDecimal.ZERO;

    @Column(nullable = false)
    private boolean ativo = true;

    /** Controle de concorrência otimista: duas baixas simultâneas não sobrescrevem o saldo. */
    @Version
    @Setter(AccessLevel.NONE)
    private Long versao;

    public void entrada(BigDecimal quantidade) {
        exigirPositiva(quantidade);
        quantidadeEstoque = quantidadeEstoque.add(quantidade);
    }

    public void saida(BigDecimal quantidade) {
        exigirPositiva(quantidade);
        if (quantidadeEstoque.compareTo(quantidade) < 0) {
            throw new RegraNegocioException("Estoque insuficiente da peça " + codigo + ": saldo "
                    + quantidadeEstoque.stripTrailingZeros().toPlainString() + ", necessário "
                    + quantidade.stripTrailingZeros().toPlainString());
        }
        quantidadeEstoque = quantidadeEstoque.subtract(quantidade);
    }

    public void ajustar(BigDecimal novoSaldo) {
        if (novoSaldo == null || novoSaldo.signum() < 0) {
            throw new RegraNegocioException("O saldo ajustado não pode ser negativo");
        }
        quantidadeEstoque = novoSaldo;
    }

    public boolean abaixoDoMinimo() {
        return quantidadeEstoque.compareTo(estoqueMinimo) < 0;
    }

    private static void exigirPositiva(BigDecimal quantidade) {
        if (quantidade == null || quantidade.signum() <= 0) {
            throw new RegraNegocioException("A quantidade deve ser maior que zero");
        }
    }
}
