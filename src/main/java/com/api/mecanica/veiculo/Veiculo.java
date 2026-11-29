package com.api.mecanica.veiculo;

import com.api.mecanica.cliente.Cliente;
import com.api.mecanica.shared.exception.RegraNegocioException;
import com.api.mecanica.shared.model.BaseEntity;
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

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "veiculo")
public class Veiculo extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoVeiculo tipo;

    /** Sem hífen, maiúscula. Padrão antigo (ABC1234) ou Mercosul (ABC1D23). */
    @Column(nullable = false, length = 7, unique = true)
    private String placa;

    @Column(nullable = false, length = 60)
    private String marca;

    @Column(nullable = false, length = 120)
    private String modelo;

    @Column(name = "codigo_fipe", length = 10)
    private String codigoFipe;

    @Column(name = "ano_fabricacao")
    private Integer anoFabricacao;

    @Column(name = "ano_modelo")
    private Integer anoModelo;

    @Column(length = 17)
    private String chassi;

    @Column(length = 11)
    private String renavam;

    private Integer eixos;

    /** Só faz sentido para unidades motorizadas. */
    @Column(name = "km_atual")
    private Long kmAtual;

    @Column(nullable = false)
    private boolean ativo = true;

    /** O hodômetro só anda para frente. */
    public void atualizarKm(Long novoKm) {
        if (novoKm == null) {
            return;
        }
        if (novoKm < 0) {
            throw new RegraNegocioException("Quilometragem não pode ser negativa");
        }
        if (kmAtual != null && novoKm < kmAtual) {
            throw new RegraNegocioException("Quilometragem informada (" + novoKm
                    + ") é menor que a atual do veículo " + placa + " (" + kmAtual + ")");
        }
        this.kmAtual = novoKm;
    }
}
