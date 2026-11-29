package com.api.mecanica.ordemservico;

import com.api.mecanica.shared.validation.PlacaValidator;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Filtros combináveis da listagem de OS (JPA Criteria via Specification).
 * Cada filtro só entra na consulta se for informado.
 */
public final class OrdemServicoSpecs {

    private OrdemServicoSpecs() {
    }

    public static Specification<OrdemServico> filtrar(OrdemServicoFiltro filtro) {
        return (root, query, cb) -> {
            List<Predicate> predicados = new ArrayList<>();

            if (filtro.status() != null && !filtro.status().isEmpty()) {
                predicados.add(root.get("status").in(filtro.status()));
            }
            if (filtro.clienteId() != null) {
                predicados.add(cb.equal(root.get("cliente").get("id"), filtro.clienteId()));
            }
            if (filtro.placa() != null && !filtro.placa().isBlank()) {
                Join<OrdemServico, OrdemServicoVeiculo> veiculos = root.join("veiculos");
                predicados.add(cb.equal(veiculos.get("veiculo").get("placa"),
                        PlacaValidator.normalizar(filtro.placa())));
                if (query != null) {
                    query.distinct(true);
                }
            }
            if (filtro.abertaDe() != null) {
                predicados.add(cb.greaterThanOrEqualTo(root.<LocalDateTime>get("dataAbertura"), filtro.abertaDe().atStartOfDay()));
            }
            if (filtro.abertaAte() != null) {
                predicados.add(cb.lessThan(root.<LocalDateTime>get("dataAbertura"), filtro.abertaAte().plusDays(1).atStartOfDay()));
            }
            return cb.and(predicados.toArray(Predicate[]::new));
        };
    }

    public record OrdemServicoFiltro(
            List<StatusOS> status,
            Long clienteId,
            String placa,
            LocalDate abertaDe,
            LocalDate abertaAte
    ) {
    }
}
