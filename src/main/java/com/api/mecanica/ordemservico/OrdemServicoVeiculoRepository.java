package com.api.mecanica.ordemservico;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;

public interface OrdemServicoVeiculoRepository extends JpaRepository<OrdemServicoVeiculo, Long> {

    @Query("""
            select count(osv) from OrdemServicoVeiculo osv
            where osv.veiculo.id = :veiculoId and osv.ordemServico.status not in :encerrados
            """)
    long contarOsEmAberto(@Param("veiculoId") Long veiculoId,
                          @Param("encerrados") Collection<StatusOS> encerrados);

    default boolean veiculoComOsEmAberto(Long veiculoId) {
        return contarOsEmAberto(veiculoId, StatusOS.ENCERRADOS) > 0;
    }

    @Query(value = """
            select osv from OrdemServicoVeiculo osv
            where osv.veiculo.id = :veiculoId
            order by osv.ordemServico.dataAbertura desc
            """,
            countQuery = "select count(osv) from OrdemServicoVeiculo osv where osv.veiculo.id = :veiculoId")
    Page<OrdemServicoVeiculo> findHistorico(@Param("veiculoId") Long veiculoId, Pageable pageable);
}
