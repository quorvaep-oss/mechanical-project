package com.api.mecanica.veiculo.composicao;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ComposicaoRepository extends JpaRepository<Composicao, Long> {

    Page<Composicao> findByClienteId(Long clienteId, Pageable pageable);

    Page<Composicao> findByClienteIdAndAtivaTrue(Long clienteId, Pageable pageable);

    @Query("""
            select cv.composicao from ComposicaoVeiculo cv
            where cv.veiculo.id = :veiculoId and cv.composicao.ativa = true
            """)
    Optional<Composicao> findAtivaPorVeiculo(@Param("veiculoId") Long veiculoId);

    @Query("""
            select count(cv) from ComposicaoVeiculo cv
            where cv.veiculo.id = :veiculoId and cv.composicao.ativa = true
            """)
    long contarComposicoesAtivasDoVeiculo(@Param("veiculoId") Long veiculoId);

    default boolean veiculoEmComposicaoAtiva(Long veiculoId) {
        return contarComposicoesAtivasDoVeiculo(veiculoId) > 0;
    }
}
