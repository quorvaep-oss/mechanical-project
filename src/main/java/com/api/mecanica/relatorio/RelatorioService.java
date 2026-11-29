package com.api.mecanica.relatorio;

import com.api.mecanica.estoque.PecaService;
import com.api.mecanica.estoque.dto.PecaResponse;
import com.api.mecanica.ordemservico.StatusOS;
import com.api.mecanica.ordemservico.orcamento.StatusItem;
import com.api.mecanica.relatorio.dto.FaturamentoPorForma;
import com.api.mecanica.relatorio.dto.FaturamentoResponse;
import com.api.mecanica.relatorio.dto.QuantidadePorStatus;
import com.api.mecanica.relatorio.dto.ServicoRanking;
import com.api.mecanica.shared.exception.RegraNegocioException;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Consultas de resumo para o dashboard (somente leitura).
 * Usa JPQL com "select new" para montar os DTOs direto na consulta.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RelatorioService {

    private final EntityManager em;
    private final PecaService pecaService;

    public List<QuantidadePorStatus> ordensPorStatus() {
        return em.createQuery("""
                        select new com.api.mecanica.relatorio.dto.QuantidadePorStatus(o.status, count(o))
                        from OrdemServico o
                        group by o.status
                        order by o.status
                        """, QuantidadePorStatus.class)
                .getResultList();
    }

    public FaturamentoResponse faturamento(LocalDate de, LocalDate ate) {
        validarPeriodo(de, ate);
        LocalDateTime inicio = de.atStartOfDay();
        LocalDateTime fim = ate.plusDays(1).atStartOfDay();

        List<FaturamentoPorForma> porForma = em.createQuery("""
                        select new com.api.mecanica.relatorio.dto.FaturamentoPorForma(p.forma, sum(p.valor), count(p))
                        from Pagamento p
                        where p.dataPagamento >= :inicio and p.dataPagamento < :fim
                        group by p.forma
                        order by sum(p.valor) desc
                        """, FaturamentoPorForma.class)
                .setParameter("inicio", inicio)
                .setParameter("fim", fim)
                .getResultList();

        BigDecimal total = porForma.stream().map(FaturamentoPorForma::total).reduce(BigDecimal.ZERO, BigDecimal::add);

        Long faturadas = em.createQuery("""
                        select count(o) from OrdemServico o
                        where o.dataFaturamento >= :inicio and o.dataFaturamento < :fim
                          and o.status in :status
                        """, Long.class)
                .setParameter("inicio", inicio)
                .setParameter("fim", fim)
                .setParameter("status", List.of(StatusOS.FATURADA, StatusOS.ENTREGUE))
                .getSingleResult();

        return new FaturamentoResponse(de, ate, total, faturadas, porForma);
    }

    public List<ServicoRanking> servicosMaisExecutados(LocalDate de, LocalDate ate, int limite) {
        validarPeriodo(de, ate);
        return em.createQuery("""
                        select new com.api.mecanica.relatorio.dto.ServicoRanking(s.id, s.descricao, count(i))
                        from ItemServico i join i.servico s
                        where i.status = :concluido
                          and i.dataConclusao >= :inicio and i.dataConclusao < :fim
                        group by s.id, s.descricao
                        order by count(i) desc
                        """, ServicoRanking.class)
                .setParameter("concluido", StatusItem.CONCLUIDO)
                .setParameter("inicio", de.atStartOfDay())
                .setParameter("fim", ate.plusDays(1).atStartOfDay())
                .setMaxResults(Math.clamp(limite, 1, 50))
                .getResultList();
    }

    public List<PecaResponse> pecasAbaixoDoMinimo() {
        return pecaService.listarAbaixoDoMinimo();
    }

    private static void validarPeriodo(LocalDate de, LocalDate ate) {
        if (de == null || ate == null || de.isAfter(ate)) {
            throw new RegraNegocioException("Informe um período válido (de <= ate)");
        }
    }
}
