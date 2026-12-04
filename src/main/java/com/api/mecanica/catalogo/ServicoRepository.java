package com.api.mecanica.catalogo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServicoRepository extends JpaRepository<Servico, Long> {

    boolean existsByDescricaoIgnoreCase(String descricao);

    boolean existsByDescricaoIgnoreCaseAndIdNot(String descricao, Long id);

    Page<Servico> findByCategoria(CategoriaServico categoria, Pageable pageable);

    Page<Servico> findByDescricaoContainingIgnoreCase(String descricao, Pageable pageable);

    Page<Servico> findByCategoriaAndDescricaoContainingIgnoreCase(CategoriaServico categoria, String descricao,
                                                                  Pageable pageable);
}
