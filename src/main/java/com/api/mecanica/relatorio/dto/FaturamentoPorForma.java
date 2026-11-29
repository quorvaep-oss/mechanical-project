package com.api.mecanica.relatorio.dto;

import com.api.mecanica.ordemservico.pagamento.FormaPagamento;

import java.math.BigDecimal;

public record FaturamentoPorForma(FormaPagamento forma, BigDecimal total, Long quantidadePagamentos) {
}
