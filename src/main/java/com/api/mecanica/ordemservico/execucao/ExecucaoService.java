package com.api.mecanica.ordemservico.execucao;

import com.api.mecanica.estoque.EstoqueService;
import com.api.mecanica.estoque.Peca;
import com.api.mecanica.ordemservico.OrdemServico;
import com.api.mecanica.ordemservico.StatusOS;
import com.api.mecanica.ordemservico.execucao.dto.ItemExecucaoResponse;
import com.api.mecanica.ordemservico.orcamento.ItemPeca;
import com.api.mecanica.ordemservico.orcamento.ItemPecaRepository;
import com.api.mecanica.ordemservico.orcamento.ItemServico;
import com.api.mecanica.ordemservico.orcamento.ItemServicoRepository;
import com.api.mecanica.ordemservico.orcamento.StatusItem;
import com.api.mecanica.ordemservico.orcamento.dto.ItemPecaResponse;
import com.api.mecanica.security.UsuarioLogado;
import com.api.mecanica.shared.exception.RecursoNaoEncontradoException;
import com.api.mecanica.shared.exception.RegraNegocioException;
import com.api.mecanica.usuario.Perfil;
import com.api.mecanica.usuario.Usuario;
import com.api.mecanica.usuario.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Execução dos serviços aprovados.
 * O chefe de oficina distribui os itens; o mecânico inicia e conclui apenas os seus.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExecucaoService {

    private final ItemServicoRepository itemServicoRepository;
    private final ItemPecaRepository itemPecaRepository;
    private final EstoqueService estoqueService;
    private final UsuarioService usuarioService;
    private final UsuarioLogado usuarioLogado;

    @Transactional
    public ItemExecucaoResponse atribuirMecanico(Long osId, Long itemId, Long mecanicoId) {
        ItemServico item = buscarItem(osId, itemId);
        exigirOsEmExecucao(item.getOrcamento().getOrdemServico());
        item.atribuir(usuarioService.buscarMecanicoAtivo(mecanicoId));
        return ItemExecucaoResponse.de(item);
    }

    /** Inicia o serviço. O primeiro item iniciado coloca a OS em EM_EXECUCAO. */
    @Transactional
    public ItemExecucaoResponse iniciar(Long osId, Long itemId) {
        ItemServico item = buscarItem(osId, itemId);
        OrdemServico os = item.getOrcamento().getOrdemServico();
        os.exigirStatus(StatusOS.APROVADA, StatusOS.EM_EXECUCAO);

        Long usuarioId = usuarioLogado.id();
        if (usuarioLogado.temPerfil(Perfil.MECANICO)) {
            if (item.getMecanico() == null) {
                item.atribuir(usuarioService.buscarMecanicoAtivo(usuarioId)); // mecânico pega o item livre
            } else if (!item.executadoPor(usuarioId)) {
                throw new AccessDeniedException("Este serviço está atribuído a outro mecânico");
            }
        }
        item.iniciar();
        if (os.getStatus() == StatusOS.APROVADA) {
            os.alterarStatus(StatusOS.EM_EXECUCAO);
        }
        return ItemExecucaoResponse.de(item);
    }

    @Transactional
    public ItemExecucaoResponse concluir(Long osId, Long itemId) {
        ItemServico item = buscarItem(osId, itemId);
        item.getOrcamento().getOrdemServico().exigirStatus(StatusOS.EM_EXECUCAO);
        if (usuarioLogado.temPerfil(Perfil.MECANICO) && !item.executadoPor(usuarioLogado.id())) {
            throw new AccessDeniedException("Este serviço está atribuído a outro mecânico");
        }
        item.concluir();
        return ItemExecucaoResponse.de(item);
    }

    /**
     * Aplica a peça no veículo: baixa do estoque (com lock na peça) e marca o item como aplicado,
     * tudo na mesma transação. Sem saldo, nada é alterado e a OS pode ir para AGUARDANDO_PECA.
     */
    @Transactional
    public ItemPecaResponse aplicarPeca(Long osId, Long itemId) {
        ItemPeca item = itemPecaRepository.findDaOs(itemId, osId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Item de peça " + itemId + " não encontrado na OS " + osId));
        OrdemServico os = item.getOrcamento().getOrdemServico();
        os.exigirStatus(StatusOS.APROVADA, StatusOS.EM_EXECUCAO);

        Peca peca = item.getPeca();
        if (peca.getQuantidadeEstoque().compareTo(item.getQuantidade()) < 0) {
            throw new RegraNegocioException("Estoque insuficiente da peça " + peca.getCodigo() + " (saldo "
                    + peca.getQuantidadeEstoque().stripTrailingZeros().toPlainString() + "). "
                    + "Coloque a OS em AGUARDANDO_PECA até a mercadoria chegar.");
        }
        item.aplicar();
        estoqueService.registrarSaida(peca.getId(), item.getQuantidade(), item.getId(),
                "Aplicada na OS " + os.getNumero() + " - placa " + item.getOsVeiculo().getVeiculo().getPlaca());
        if (os.getStatus() == StatusOS.APROVADA) {
            os.alterarStatus(StatusOS.EM_EXECUCAO);
        }
        return ItemPecaResponse.de(item);
    }

    /** Fila do mecânico logado. */
    public List<ItemExecucaoResponse> meusItens() {
        Usuario mecanico = usuarioService.buscarEntidade(usuarioLogado.id());
        return itemServicoRepository
                .findPendentesDoMecanico(mecanico.getId(), StatusItem.CONCLUIDO, StatusOS.ENCERRADOS)
                .stream().map(ItemExecucaoResponse::de).toList();
    }

    private ItemServico buscarItem(Long osId, Long itemId) {
        return itemServicoRepository.findDaOs(itemId, osId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Item de serviço " + itemId + " não encontrado na OS " + osId));
    }

    private static void exigirOsEmExecucao(OrdemServico os) {
        if (!os.getStatus().emExecucao()) {
            throw new RegraNegocioException("A OS " + os.getNumero() + " não está aprovada/em execução (atual: "
                    + os.getStatus() + ")");
        }
    }
}
