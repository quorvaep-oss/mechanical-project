package com.api.mecanica.ordemservico.orcamento;

import com.api.mecanica.ordemservico.StatusOS;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ItemServicoRepository extends JpaRepository<ItemServico, Long> {

    @Query("select i from ItemServico i where i.id = :itemId and i.orcamento.ordemServico.id = :osId")
    Optional<ItemServico> findDaOs(@Param("itemId") Long itemId, @Param("osId") Long osId);

    /** Fila de trabalho do mecânico: itens aprovados, não concluídos, de OS em aberto. */
    @Query("""
            select i from ItemServico i
            where i.mecanico.id = :mecanicoId
              and i.aprovado = true
              and i.status <> :concluido
              and i.orcamento.ordemServico.status not in :encerrados
            order by i.orcamento.ordemServico.dataAbertura asc, i.id asc
            """)
    List<ItemServico> findPendentesDoMecanico(@Param("mecanicoId") Long mecanicoId,
                                             @Param("concluido") StatusItem concluido,
                                             @Param("encerrados") Collection<StatusOS> encerrados);

    List<ItemServico> findByOsVeiculoIdAndAprovadoTrueOrderByIdAsc(Long osVeiculoId);
}
