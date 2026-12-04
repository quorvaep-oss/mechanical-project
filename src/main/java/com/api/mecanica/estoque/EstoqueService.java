package com.api.mecanica.estoque;

import com.api.mecanica.estoque.dto.AjusteEstoqueRequest;
import com.api.mecanica.estoque.dto.EntradaEstoqueRequest;
import com.api.mecanica.estoque.dto.MovimentacaoResponse;
import com.api.mecanica.security.UsuarioLogado;
import com.api.mecanica.shared.dto.PageResponse;
import com.api.mecanica.shared.exception.RecursoNaoEncontradoException;
import com.api.mecanica.shared.exception.RegraNegocioException;
import com.api.mecanica.usuario.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Único ponto que altera o saldo das peças. Toda alteração:
 * <ol>
 *   <li>trava a linha da peça (lock pessimista) para evitar duas baixas ao mesmo tempo</li>
 *   <li>altera o saldo pela regra da entidade (nunca negativo)</li>
 *   <li>grava uma MovimentacaoEstoque com saldo anterior e posterior</li>
 * </ol>
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EstoqueService {

    private final PecaRepository pecaRepository;
    private final MovimentacaoEstoqueRepository movimentacaoRepository;
    private final UsuarioService usuarioService;
    private final UsuarioLogado usuarioLogado;

    @Transactional
    public MovimentacaoResponse registrarEntrada(EntradaEstoqueRequest req) {
        Peca peca = travarPeca(req.pecaId());
        if (!peca.isAtivo()) {
            throw new RegraNegocioException("A peça " + peca.getCodigo() + " está inativa");
        }
        BigDecimal saldoAnterior = peca.getQuantidadeEstoque();
        peca.entrada(req.quantidade());
        return MovimentacaoResponse.de(registrar(peca, TipoMovimentacao.ENTRADA, req.quantidade(),
                saldoAnterior, null, req.observacao()));
    }

    @Transactional
    public MovimentacaoResponse ajustar(AjusteEstoqueRequest req) {
        Peca peca = travarPeca(req.pecaId());
        BigDecimal saldoAnterior = peca.getQuantidadeEstoque();
        if (saldoAnterior.compareTo(req.novoSaldo()) == 0) {
            throw new RegraNegocioException("O saldo informado é igual ao saldo atual");
        }
        peca.ajustar(req.novoSaldo());
        BigDecimal diferenca = req.novoSaldo().subtract(saldoAnterior).abs();
        return MovimentacaoResponse.de(registrar(peca, TipoMovimentacao.AJUSTE, diferenca, saldoAnterior,
                null, req.observacao()));
    }

    /** Baixa de peça aplicada em OS. Lança RegraNegocioException se não houver saldo. */
    @Transactional
    public MovimentacaoEstoque registrarSaida(Long pecaId, BigDecimal quantidade, Long itemPecaId,
                                              String observacao) {
        Peca peca = travarPeca(pecaId);
        BigDecimal saldoAnterior = peca.getQuantidadeEstoque();
        peca.saida(quantidade);
        return registrar(peca, TipoMovimentacao.SAIDA, quantidade, saldoAnterior, itemPecaId, observacao);
    }

    /** Devolve ao estoque uma peça que tinha sido baixada (ex.: OS cancelada). */
    @Transactional
    public MovimentacaoEstoque registrarEstorno(Long pecaId, BigDecimal quantidade, Long itemPecaId,
                                                String observacao) {
        Peca peca = travarPeca(pecaId);
        BigDecimal saldoAnterior = peca.getQuantidadeEstoque();
        peca.entrada(quantidade);
        return registrar(peca, TipoMovimentacao.ESTORNO, quantidade, saldoAnterior, itemPecaId, observacao);
    }

    public PageResponse<MovimentacaoResponse> extrato(Long pecaId, Pageable pageable) {
        if (!pecaRepository.existsById(pecaId)) {
            throw RecursoNaoEncontradoException.de("Peça", pecaId);
        }
        return PageResponse.of(movimentacaoRepository.findByPecaIdOrderByDataDesc(pecaId, pageable),
                MovimentacaoResponse::de);
    }

    private Peca travarPeca(Long pecaId) {
        return pecaRepository.findByIdParaAtualizacao(pecaId)
                .orElseThrow(() -> RecursoNaoEncontradoException.de("Peça", pecaId));
    }

    private MovimentacaoEstoque registrar(Peca peca, TipoMovimentacao tipo, BigDecimal quantidade,
                                          BigDecimal saldoAnterior, Long itemPecaId, String observacao) {
        var usuario = usuarioService.buscarEntidade(usuarioLogado.id());
        return movimentacaoRepository.save(
                new MovimentacaoEstoque(peca, usuario, tipo, quantidade, saldoAnterior, itemPecaId, observacao));
    }
}
