package com.api.mecanica.catalogo;

import com.api.mecanica.shared.model.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** Serviço do catálogo da oficina (ex.: "Troca de lonas de freio - eixo"). */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "servico")
public class Servico extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CategoriaServico categoria;

    @Column(name = "tempo_padrao_horas", nullable = false, precision = 5, scale = 2)
    private BigDecimal tempoPadraoHoras;

    @Column(name = "valor_padrao", nullable = false, precision = 12, scale = 2)
    private BigDecimal valorPadrao;

    @Column(nullable = false)
    private boolean ativo = true;
}
