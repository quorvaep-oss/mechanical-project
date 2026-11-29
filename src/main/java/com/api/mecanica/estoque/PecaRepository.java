package com.api.mecanica.estoque;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PecaRepository extends JpaRepository<Peca, Long> {

    boolean existsByCodigoIgnoreCase(String codigo);

    boolean existsByCodigoIgnoreCaseAndIdNot(String codigo, Long id);

    Page<Peca> findByCodigoContainingIgnoreCaseOrDescricaoContainingIgnoreCase(String codigo, String descricao,
                                                                               Pageable pageable);

    /** Trava a linha da peça até o fim da transação (usado nas movimentações de estoque). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Peca p where p.id = :id")
    Optional<Peca> findByIdParaAtualizacao(@Param("id") Long id);

    @Query("select p from Peca p where p.ativo = true and p.quantidadeEstoque < p.estoqueMinimo order by p.descricao")
    List<Peca> findAbaixoDoMinimo();
}
