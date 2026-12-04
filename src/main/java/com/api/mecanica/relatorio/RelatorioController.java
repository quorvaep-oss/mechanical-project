package com.api.mecanica.relatorio;

import com.api.mecanica.estoque.dto.PecaResponse;
import com.api.mecanica.relatorio.dto.FaturamentoResponse;
import com.api.mecanica.relatorio.dto.QuantidadePorStatus;
import com.api.mecanica.relatorio.dto.ServicoRanking;
import com.api.mecanica.security.Permissoes;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Relatórios")
@RestController
@RequestMapping("/relatorios")
@RequiredArgsConstructor
@PreAuthorize(Permissoes.GESTAO)
public class RelatorioController {

    private final RelatorioService service;

    @Operation(summary = "Quantidade de OS por status")
    @GetMapping("/ordens-por-status")
    public List<QuantidadePorStatus> ordensPorStatus() {
        return service.ordensPorStatus();
    }

    @Operation(summary = "Faturamento (pagamentos recebidos) no período, por forma de pagamento")
    @GetMapping("/faturamento")
    public FaturamentoResponse faturamento(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate de,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ate) {
        return service.faturamento(de, ate);
    }

    @Operation(summary = "Serviços mais executados (concluídos) no período")
    @GetMapping("/servicos-mais-executados")
    public List<ServicoRanking> servicosMaisExecutados(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate de,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ate,
            @RequestParam(defaultValue = "10") int limite) {
        return service.servicosMaisExecutados(de, ate, limite);
    }

    @Operation(summary = "Peças ativas com saldo abaixo do estoque mínimo")
    @GetMapping("/pecas-abaixo-do-minimo")
    public List<PecaResponse> pecasAbaixoDoMinimo() {
        return service.pecasAbaixoDoMinimo();
    }
}
