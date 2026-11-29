package com.api.mecanica.veiculo.composicao;

import com.api.mecanica.cliente.Cliente;
import com.api.mecanica.shared.model.BaseEntity;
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
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Conjunto cavalo + implementos montado num período (ex.: um bitrem). */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "composicao")
public class Composicao extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoComposicao tipo;

    @Column(length = 150)
    private String descricao;

    @Column(nullable = false)
    private boolean ativa = true;

    @Column(name = "data_montagem", nullable = false)
    private LocalDate dataMontagem;

    @Column(name = "data_desmontagem")
    private LocalDate dataDesmontagem;

    @OrderBy("posicao ASC")
    @OneToMany(mappedBy = "composicao", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ComposicaoVeiculo> unidades = new ArrayList<>();

    public void adicionarUnidade(Veiculo veiculo, int posicao) {
        unidades.add(new ComposicaoVeiculo(this, veiculo, posicao));
    }

    public void desmontar() {
        this.ativa = false;
        this.dataDesmontagem = LocalDate.now();
    }
}
