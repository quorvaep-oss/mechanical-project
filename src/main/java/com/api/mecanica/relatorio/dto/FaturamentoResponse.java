package com.api.mecanica.relatorio.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record FaturamentoResponse(
        LocalDate de,
        LocalDate ate,
        BigDecimal totalRecebido,
        Long ordensFaturadas,
        List<FaturamentoPorForma> porForma
) {
}
