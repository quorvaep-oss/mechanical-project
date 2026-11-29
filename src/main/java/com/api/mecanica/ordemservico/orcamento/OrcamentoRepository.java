package com.api.mecanica.ordemservico.orcamento;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrcamentoRepository extends JpaRepository<Orcamento, Long> {

    Optional<Orcamento> findByIdAndOrdemServicoId(Long id, Long ordemServicoId);

    List<Orcamento> findByOrdemServicoIdOrderByIdAsc(Long ordemServicoId);
}
