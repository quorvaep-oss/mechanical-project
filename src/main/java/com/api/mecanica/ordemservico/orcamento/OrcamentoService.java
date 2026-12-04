package com.api.mecanica.ordemservico.orcamento;

import com.api.mecanica.catalogo.Servico;
import com.api.mecanica.catalogo.ServicoService;
import com.api.mecanica.estoque.Peca;
import com.api.mecanica.estoque.PecaService;
import com.api.mecanica.ordemservico.OrdemServico;
import com.api.mecanica.ordemservico.OrdemServicoService;
import com.api.mecanica.ordemservico.StatusOS;
import com.api.mecanica.ordemservico.orcamento.dto.CriarOrcamentoRequest;
import com.api.mecanica.ordemservico.orcamento.dto.ItemPecaRequest;
import com.api.mecanica.ordemservico.orcamento.dto.ItemServicoRequest;
import com.api.mecanica.ordemservico.orcamento.dto.OrcamentoResponse;
import com.api.mecanica.ordemservico.orcamento.dto.RespostaOrcamentoRequest;
import com.api.mecanica.shared.exception.RecursoNaoEncontradoException;
import com.api.mecanica.shared.exception.RegraNegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrcamentoService {

    private final OrcamentoRepository repository;
    private final OrdemServicoService ordemServicoService;
    private final ServicoService servicoService;
    private final PecaService pecaService;

    /**
     * Cria um orçamento em RASCUNHO. Só pode haver um orçamento pendente por vez.
     * <ul>
     *   <li>INICIAL: enquanto a OS não tem orçamento aprovado (OS em ABERTA/EM_DIAGNOSTICO)</li>
     *   <li>COMPLEMENTAR: problema novo achado com a OS APROVADA, EM_EXECUCAO ou AGUARDANDO_PECA.
     *       Ao enviar, a OS volta para AGUARDANDO_APROVACAO; após a resposta, retorna à execução.</li>
     * </ul>
     */
    @Transactional
    public OrcamentoResponse criar(Long osId, CriarOrcamentoRequest req) {
        OrdemServico os = ordemServicoService.buscarEntidade(osId);
        if (os.getOrcamentos().stream().anyMatch(o -> o.getStatus().pendente())) {
            throw new RegraNegocioException("Já existe um orçamento em aberto nesta OS. Envie ou conclua-o antes.");
        }
        TipoOrcamento tipo = definirTipo(os);
        Orcamento orcamento = repository.save(new Orcamento(os, tipo, req == null ? null : req.observacao()));
        os.adicionarOrcamento(orcamento);
        return OrcamentoResponse.de(orcamento);
    }

    @Transactional
    public OrcamentoResponse adicionarItemServico(Long osId, Long orcamentoId, ItemServicoRequest req) {
        Orcamento orcamento = buscarEntidade(osId, orcamentoId);
        Servico servico = servicoService.buscarAtivo(req.servicoId());

        ItemServico item = new ItemServico();
        item.setOsVeiculo(orcamento.getOrdemServico().buscarUnidade(req.osVeiculoId()));
        item.setServico(servico);
        item.setDescricao(StringUtils.hasText(req.descricao()) ? req.descricao().trim() : servico.getDescricao());
        item.setHorasEstimadas(req.horasEstimadas() != null ? req.horasEstimadas() : servico.getTempoPadraoHoras());
        item.setValor(req.valor() != null ? req.valor() : servico.getValorPadrao());
        orcamento.adicionar(item);
        repository.flush();
        return OrcamentoResponse.de(orcamento);
    }

    @Transactional
    public OrcamentoResponse adicionarItemPeca(Long osId, Long orcamentoId, ItemPecaRequest req) {
        Orcamento orcamento = buscarEntidade(osId, orcamentoId);
        Peca peca = pecaService.buscarAtiva(req.pecaId());

        ItemPeca item = new ItemPeca();
        item.setOsVeiculo(orcamento.getOrdemServico().buscarUnidade(req.osVeiculoId()));
        item.setPeca(peca);
        item.setQuantidade(req.quantidade());
        item.setValorUnitario(req.valorUnitario() != null ? req.valorUnitario() : peca.getPrecoVenda());
        orcamento.adicionar(item);
        repository.flush();
        return OrcamentoResponse.de(orcamento);
    }

    @Transactional
    public OrcamentoResponse removerItemServico(Long osId, Long orcamentoId, Long itemId) {
        Orcamento orcamento = buscarEntidade(osId, orcamentoId);
        orcamento.removerItemServico(itemId);
        return OrcamentoResponse.de(orcamento);
    }

    @Transactional
    public OrcamentoResponse removerItemPeca(Long osId, Long orcamentoId, Long itemId) {
        Orcamento orcamento = buscarEntidade(osId, orcamentoId);
        orcamento.removerItemPeca(itemId);
        return OrcamentoResponse.de(orcamento);
    }

    /** Fecha o orçamento para edição; a OS passa para AGUARDANDO_APROVACAO. */
    @Transactional
    public OrcamentoResponse enviar(Long osId, Long orcamentoId) {
        Orcamento orcamento = buscarEntidade(osId, orcamentoId);
        orcamento.enviar();
        orcamento.getOrdemServico().alterarStatus(StatusOS.AGUARDANDO_APROVACAO);
        return OrcamentoResponse.de(orcamento);
    }

    /**
     * Registra a aprovação (total/parcial) ou reprovação do cliente e atualiza o valor e o status da OS:
     * <ul>
     *   <li>orçamento inicial aprovado: OS vai para APROVADA</li>
     *   <li>orçamento inicial reprovado: OS volta para EM_DIAGNOSTICO (pode-se refazer o orçamento ou cancelar)</li>
     *   <li>orçamento complementar: OS volta para a execução (ou APROVADA se nada foi iniciado)</li>
     * </ul>
     */
    @Transactional
    public OrcamentoResponse responder(Long osId, Long orcamentoId, RespostaOrcamentoRequest req) {
        Orcamento orcamento = buscarEntidade(osId, orcamentoId);
        if (req.aprovarTodos()) {
            orcamento.responder(orcamento.idsItensServico(), orcamento.idsItensPeca());
        } else {
            orcamento.responder(req.servicos(), req.pecas());
        }

        OrdemServico os = orcamento.getOrdemServico();
        os.recalcularTotal();
        boolean reprovado = orcamento.getStatus() == StatusOrcamento.REPROVADO;
        if (orcamento.getTipo() == TipoOrcamento.INICIAL) {
            os.alterarStatus(reprovado ? StatusOS.EM_DIAGNOSTICO : StatusOS.APROVADA);
        } else {
            os.alterarStatus(os.execucaoIniciada() ? StatusOS.EM_EXECUCAO : StatusOS.APROVADA);
        }
        return OrcamentoResponse.de(orcamento);
    }

    public OrcamentoResponse buscar(Long osId, Long orcamentoId) {
        return OrcamentoResponse.de(buscarEntidade(osId, orcamentoId));
    }

    public List<OrcamentoResponse> listar(Long osId) {
        ordemServicoService.buscarEntidade(osId);
        return repository.findByOrdemServicoIdOrderByIdAsc(osId).stream().map(OrcamentoResponse::de).toList();
    }

    public Orcamento buscarEntidade(Long osId, Long orcamentoId) {
        return repository.findByIdAndOrdemServicoId(orcamentoId, osId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Orçamento " + orcamentoId + " não encontrado na OS " + osId));
    }

    private TipoOrcamento definirTipo(OrdemServico os) {
        boolean temOrcamentoAprovado = os.getOrcamentos().stream().anyMatch(o -> o.getStatus().comItensAprovados());
        if (!temOrcamentoAprovado) {
            os.exigirStatus(StatusOS.ABERTA, StatusOS.EM_DIAGNOSTICO);
            if (os.getStatus() == StatusOS.ABERTA) {
                os.alterarStatus(StatusOS.EM_DIAGNOSTICO);
            }
            return TipoOrcamento.INICIAL;
        }
        if (!os.getStatus().emExecucao()) {
            throw new RegraNegocioException("Orçamento complementar só pode ser criado com a OS aprovada ou em "
                    + "execução (atual: " + os.getStatus() + ")");
        }
        return TipoOrcamento.COMPLEMENTAR;
    }
}
