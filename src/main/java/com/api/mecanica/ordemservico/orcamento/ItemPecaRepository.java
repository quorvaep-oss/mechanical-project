package com.api.mecanica.ordemservico.orcamento;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ItemPecaRepository extends JpaRepository<ItemPeca, Long> {

    @Query("select i from ItemPeca i where i.id = :itemId and i.orcamento.ordemServico.id = :osId")
    Optional<ItemPeca> findDaOs(@Param("itemId") Long itemId, @Param("osId") Long osId);

    @Query("select i from ItemPeca i where i.orcamento.ordemServico.id = :osId and i.aplicado = true")
    List<ItemPeca> findAplicadosDaOs(@Param("osId") Long osId);

    List<ItemPeca> findByOsVeiculoIdAndAprovadoTrueOrderByIdAsc(Long osVeiculoId);
}
