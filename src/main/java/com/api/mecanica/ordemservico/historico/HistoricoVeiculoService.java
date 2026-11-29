package com.api.mecanica.ordemservico.historico;

import com.api.mecanica.ordemservico.OrdemServico;
import com.api.mecanica.ordemservico.OrdemServicoVeiculo;
import com.api.mecanica.ordemservico.OrdemServicoVeiculoRepository;
import com.api.mecanica.ordemservico.orcamento.ItemPecaRepository;
import com.api.mecanica.ordemservico.orcamento.ItemServicoRepository;
import com.api.mecanica.shared.dto.PageResponse;
import com.api.mecanica.veiculo.VeiculoService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Histórico de manutenção por placa (útil para garantia: "essa peça foi trocada aqui?"). */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HistoricoVeiculoService {

    private final VeiculoService veiculoService;
    private final OrdemServicoVeiculoRepository osVeiculoRepository;
    private final ItemServicoRepository itemServicoRepository;
    private final ItemPecaRepository itemPecaRepository;

    public PageResponse<HistoricoVeiculoResponse> historico(Long veiculoId, Pageable pageable) {
        veiculoService.buscarEntidade(veiculoId);
        Pageable semOrdenacao = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize());
        return PageResponse.of(osVeiculoRepository.findHistorico(veiculoId, semOrdenacao), this::montar);
    }

    private HistoricoVeiculoResponse montar(OrdemServicoVeiculo osv) {
        OrdemServico os = osv.getOrdemServico();

        List<HistoricoVeiculoResponse.Servico> servicos = itemServicoRepository
                .findByOsVeiculoIdAndAprovadoTrueOrderByIdAsc(osv.getId()).stream()
                .map(i -> new HistoricoVeiculoResponse.Servico(i.getDescricao(), i.getStatus(),
                        i.getMecanico() == null ? null : i.getMecanico().getNome(), i.getDataConclusao()))
                .toList();

        List<HistoricoVeiculoResponse.Peca> pecas = itemPecaRepository
                .findByOsVeiculoIdAndAprovadoTrueOrderByIdAsc(osv.getId()).stream()
                .map(i -> new HistoricoVeiculoResponse.Peca(i.getPeca().getCodigo(), i.getPeca().getDescricao(),
                        i.getQuantidade(), i.isAplicado(), i.getDataAplicacao()))
                .toList();

        return new HistoricoVeiculoResponse(os.getId(), os.getNumero(), os.getStatus(), os.getDataAbertura(),
                os.getDataConclusao(), osv.getKmEntrada(), os.getQueixaCliente(), servicos, pecas);
    }
}
