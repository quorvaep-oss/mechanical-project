package com.api.mecanica.ordemservico.pagamento;

import com.api.mecanica.ordemservico.OrdemServico;
import com.api.mecanica.ordemservico.OrdemServicoService;
import com.api.mecanica.ordemservico.StatusOS;
import com.api.mecanica.ordemservico.pagamento.dto.PagamentoRequest;
import com.api.mecanica.ordemservico.pagamento.dto.PagamentoResponse;
import com.api.mecanica.security.UsuarioLogado;
import com.api.mecanica.shared.exception.RegraNegocioException;
import com.api.mecanica.usuario.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Pagamentos da OS. Aceita mais de um pagamento (ex.: parte no PIX, parte no cartão).
 * Quando a soma atinge o valor total, a OS vai automaticamente para FATURADA.
 * Este MVP não emite nota fiscal.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PagamentoService {

    private final PagamentoRepository repository;
    private final OrdemServicoService ordemServicoService;
    private final UsuarioService usuarioService;
    private final UsuarioLogado usuarioLogado;

    @Transactional
    public PagamentoResponse registrar(Long osId, PagamentoRequest req) {
        OrdemServico os = ordemServicoService.buscarEntidade(osId);
        os.exigirStatus(StatusOS.CONCLUIDA);

        int parcelas = req.parcelas() == null ? 1 : req.parcelas();
        if (parcelas > 1 && !req.forma().permiteParcelamento()) {
            throw new RegraNegocioException("Parcelamento só é permitido no cartão de crédito");
        }
        if (req.valor().compareTo(os.getSaldoAPagar()) > 0) {
            throw new RegraNegocioException("O valor informado (" + req.valor() + ") é maior que o saldo a pagar ("
                    + os.getSaldoAPagar() + ")");
        }

        Pagamento pagamento = repository.save(new Pagamento(os, usuarioService.buscarEntidade(usuarioLogado.id()),
                req.forma(), req.valor(), parcelas, req.observacao()));
        os.adicionarPagamento(pagamento);
        if (os.getSaldoAPagar().signum() == 0) {
            os.alterarStatus(StatusOS.FATURADA);
        }
        return PagamentoResponse.de(pagamento);
    }

    public List<PagamentoResponse> listar(Long osId) {
        ordemServicoService.buscarEntidade(osId);
        return repository.findByOrdemServicoIdOrderByDataPagamentoAsc(osId).stream()
                .map(PagamentoResponse::de).toList();
    }
}
