package com.api.mecanica.ordemservico.historico;

import com.api.mecanica.shared.dto.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Veículos")
@RestController
@RequiredArgsConstructor
public class HistoricoVeiculoController {

    private final HistoricoVeiculoService service;

    @Operation(summary = "Histórico de manutenção da unidade (OS mais recentes primeiro)")
    @GetMapping("/veiculos/{veiculoId}/historico")
    public PageResponse<HistoricoVeiculoResponse> historico(@PathVariable Long veiculoId,
                                                            @PageableDefault(size = 10) Pageable pageable) {
        return service.historico(veiculoId, pageable);
    }
}
