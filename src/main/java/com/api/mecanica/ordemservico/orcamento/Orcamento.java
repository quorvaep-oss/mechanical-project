package com.api.mecanica.ordemservico.orcamento;

import com.api.mecanica.ordemservico.OrdemServico;
import com.api.mecanica.shared.exception.RegraNegocioException;
import com.api.mecanica.shared.model.BaseEntity;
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
import java.util.Set;
import java.util.stream.Collectors;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "orcamento")
public class Orcamento extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ordem_servico_id", nullable = false)
    private OrdemServico ordemServico;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private TipoOrcamento tipo;

    @Setter(AccessLevel.NONE)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private StatusOrcamento status = StatusOrcamento.RASCUNHO;

    @Column(length = 500)
    private String observacao;

    @Setter(AccessLevel.NONE)
    @Column(name = "data_envio")
    private LocalDateTime dataEnvio;

    @Setter(AccessLevel.NONE)
    @Column(name = "data_resposta")
    private LocalDateTime dataResposta;

    @OrderBy("id ASC")
    @OneToMany(mappedBy = "orcamento", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemServico> itensServico = new ArrayList<>();

    @OrderBy("id ASC")
    @OneToMany(mappedBy = "orcamento", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemPeca> itensPeca = new ArrayList<>();

    public Orcamento(OrdemServico ordemServico, TipoOrcamento tipo, String observacao) {
        this.ordemServico = ordemServico;
        this.tipo = tipo;
        this.observacao = observacao;
    }

    public void adicionar(ItemServico item) {
        exigirRascunho();
        item.setOrcamento(this);
        itensServico.add(item);
    }

    public void adicionar(ItemPeca item) {
        exigirRascunho();
        item.setOrcamento(this);
        itensPeca.add(item);
    }

    public void removerItemServico(Long itemId) {
        exigirRascunho();
        if (!itensServico.removeIf(i -> i.getId().equals(itemId))) {
            throw new RegraNegocioException("Item de serviço " + itemId + " não pertence a este orçamento");
        }
    }

    public void removerItemPeca(Long itemId) {
        exigirRascunho();
        if (!itensPeca.removeIf(i -> i.getId().equals(itemId))) {
            throw new RegraNegocioException("Item de peça " + itemId + " não pertence a este orçamento");
        }
    }

    /** Fecha o orçamento para edição e o envia ao cliente. */
    public void enviar() {
        exigirRascunho();
        if (itensServico.isEmpty() && itensPeca.isEmpty()) {
            throw new RegraNegocioException("Inclua ao menos um item antes de enviar o orçamento");
        }
        this.status = StatusOrcamento.AGUARDANDO_APROVACAO;
        this.dataEnvio = LocalDateTime.now();
    }

    /**
     * Registra a resposta do cliente. Itens cujo id está nos conjuntos ficam aprovados; os demais, reprovados.
     * O status resultante é APROVADO (todos), APROVADO_PARCIAL (alguns) ou REPROVADO (nenhum).
     */
    public void responder(Set<Long> servicosAprovados, Set<Long> pecasAprovadas) {
        if (status != StatusOrcamento.AGUARDANDO_APROVACAO) {
            throw new RegraNegocioException("Só é possível responder um orçamento enviado (atual: " + status + ")");
        }
        validarIds(servicosAprovados, itensServico.stream().map(ItemServico::getId).collect(Collectors.toSet()),
                "serviço");
        validarIds(pecasAprovadas, itensPeca.stream().map(ItemPeca::getId).collect(Collectors.toSet()), "peça");

        itensServico.forEach(i -> i.setAprovado(servicosAprovados.contains(i.getId())));
        itensPeca.forEach(i -> i.setAprovado(pecasAprovadas.contains(i.getId())));

        int total = itensServico.size() + itensPeca.size();
        int aprovados = servicosAprovados.size() + pecasAprovadas.size();
        if (aprovados == 0) {
            status = StatusOrcamento.REPROVADO;
        } else if (aprovados == total) {
            status = StatusOrcamento.APROVADO;
        } else {
            status = StatusOrcamento.APROVADO_PARCIAL;
        }
        dataResposta = LocalDateTime.now();
    }

    public Set<Long> idsItensServico() {
        return itensServico.stream().map(ItemServico::getId).collect(Collectors.toSet());
    }

    public Set<Long> idsItensPeca() {
        return itensPeca.stream().map(ItemPeca::getId).collect(Collectors.toSet());
    }

    private static void validarIds(Set<Long> informados, Set<Long> existentes, String tipo) {
        for (Long id : informados) {
            if (!existentes.contains(id)) {
                throw new RegraNegocioException("O item de " + tipo + " " + id + " não pertence a este orçamento");
            }
        }
    }

    public BigDecimal getValorTotal() {
        BigDecimal servicos = itensServico.stream().map(ItemServico::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal pecas = itensPeca.stream().map(ItemPeca::getValorTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return servicos.add(pecas);
    }

    public BigDecimal getValorAprovado() {
        BigDecimal servicos = itensServico.stream().filter(ItemServico::isAprovado).map(ItemServico::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal pecas = itensPeca.stream().filter(ItemPeca::isAprovado).map(ItemPeca::getValorTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return servicos.add(pecas);
    }

    public void exigirRascunho() {
        if (status != StatusOrcamento.RASCUNHO) {
            throw new RegraNegocioException("O orçamento só pode ser alterado enquanto está em RASCUNHO (atual: "
                    + status + ")");
        }
    }
}
