package com.api.mecanica.ordemservico;

import com.api.mecanica.cliente.Cliente;
import com.api.mecanica.cliente.ClienteService;
import com.api.mecanica.estoque.EstoqueService;
import com.api.mecanica.ordemservico.dto.AbrirOsRequest;
import com.api.mecanica.ordemservico.dto.OrdemServicoResponse;
import com.api.mecanica.ordemservico.dto.OrdemServicoResumoResponse;
import com.api.mecanica.ordemservico.orcamento.ItemPeca;
import com.api.mecanica.security.UsuarioLogado;
import com.api.mecanica.shared.dto.PageResponse;
import com.api.mecanica.shared.exception.RecursoNaoEncontradoException;
import com.api.mecanica.shared.exception.RegraNegocioException;
import com.api.mecanica.usuario.UsuarioService;
import com.api.mecanica.veiculo.Veiculo;
import com.api.mecanica.veiculo.VeiculoService;
import com.api.mecanica.veiculo.composicao.Composicao;
import com.api.mecanica.veiculo.composicao.ComposicaoService;
import com.api.mecanica.veiculo.composicao.ComposicaoVeiculo;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.Year;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrdemServicoService {

    private final OrdemServicoRepository repository;
    private final OrdemServicoVeiculoRepository osVeiculoRepository;
    private final ClienteService clienteService;
    private final VeiculoService veiculoService;
    private final ComposicaoService composicaoService;
    private final UsuarioService usuarioService;
    private final UsuarioLogado usuarioLogado;
    private final EstoqueService estoqueService;

    /**
     * Abre a OS (check-in).
     * <ul>
     *   <li>cliente ativo; veículos ativos e do cliente</li>
     *   <li>com composicaoId, todas as unidades da composição entram</li>
     *   <li>um veículo não pode estar em duas OS em aberto</li>
     *   <li>km de entrada atualiza o hodômetro do veículo (não pode diminuir)</li>
     * </ul>
     */
    @Transactional
    public OrdemServicoResponse abrir(AbrirOsRequest req) {
        Cliente cliente = clienteService.buscarAtivo(req.clienteId());

        Map<Long, AbrirOsRequest.VeiculoEntrada> entradas = new LinkedHashMap<>();
        if (req.composicaoId() != null) {
            Composicao composicao = composicaoService.buscarEntidade(req.composicaoId());
            if (!composicao.isAtiva() || !composicao.getCliente().getId().equals(cliente.getId())) {
                throw new RegraNegocioException("A composição informada não está ativa ou não é deste cliente");
            }
            for (ComposicaoVeiculo unidade : composicao.getUnidades()) {
                Long veiculoId = unidade.getVeiculo().getId();
                entradas.put(veiculoId, new AbrirOsRequest.VeiculoEntrada(veiculoId, null, null, null));
            }
        }
        List<AbrirOsRequest.VeiculoEntrada> informados = req.veiculos() == null ? List.of() : req.veiculos();
        informados.forEach(v -> entradas.put(v.veiculoId(), v)); // dados de check-in sobrescrevem
        if (entradas.isEmpty()) {
            throw new RegraNegocioException("Informe ao menos um veículo ou uma composição");
        }

        OrdemServico os = new OrdemServico();
        os.setNumero(gerarNumero());
        os.setCliente(cliente);
        os.setUsuarioAbertura(usuarioService.buscarEntidade(usuarioLogado.id()));
        os.setQueixaCliente(req.queixaCliente().trim());
        os.setDataAbertura(LocalDateTime.now());
        os.setDataPrevisao(req.dataPrevisao());

        for (AbrirOsRequest.VeiculoEntrada entrada : entradas.values()) {
            Veiculo veiculo = veiculoService.buscarAtivoDoCliente(entrada.veiculoId(), cliente.getId());
            if (osVeiculoRepository.veiculoComOsEmAberto(veiculo.getId())) {
                throw new RegraNegocioException("O veículo " + veiculo.getPlaca() + " já está em outra OS em aberto");
            }
            veiculo.atualizarKm(entrada.kmEntrada());
            os.adicionarVeiculo(veiculo, entrada.kmEntrada(), entrada.nivelCombustivel(), entrada.avarias());
        }
        return OrdemServicoMapper.detalhe(repository.save(os));
    }

    /**
     * Transições manuais (ex.: iniciar diagnóstico, aguardar peça, retomar execução).
     * As demais acontecem pelas operações próprias: orçamento, aprovação, conclusão, pagamento, cancelamento.
     */
    @Transactional
    public OrdemServicoResponse alterarStatus(Long id, StatusOS novo) {
        if (!StatusOS.MANUAIS.contains(novo)) {
            throw new RegraNegocioException("O status " + novo + " não pode ser definido manualmente. "
                    + "Use a operação correspondente (orçamento, aprovação, conclusão, pagamento ou cancelamento).");
        }
        OrdemServico os = buscarEntidade(id);
        os.alterarStatus(novo);
        return OrdemServicoMapper.detalhe(os);
    }

    @Transactional
    public OrdemServicoResponse registrarDiagnostico(Long id, String diagnostico) {
        OrdemServico os = buscarEntidade(id);
        os.exigirStatus(StatusOS.ABERTA, StatusOS.EM_DIAGNOSTICO);
        if (os.getStatus() == StatusOS.ABERTA) {
            os.alterarStatus(StatusOS.EM_DIAGNOSTICO);
        }
        os.setDiagnostico(diagnostico.trim());
        return OrdemServicoMapper.detalhe(os);
    }

    /**
     * Conclui a OS: todos os serviços aprovados concluídos e todas as peças aprovadas aplicadas.
     * Se o valor total for zero (ex.: só garantia), a OS já fica FATURADA.
     */
    @Transactional
    public OrdemServicoResponse concluir(Long id) {
        OrdemServico os = buscarEntidade(id);
        os.exigirStatus(StatusOS.EM_EXECUCAO);
        List<String> pendencias = os.pendenciasParaConclusao();
        if (!pendencias.isEmpty()) {
            throw new RegraNegocioException("A OS " + os.getNumero() + " ainda tem pendências: "
                    + String.join("; ", pendencias));
        }
        os.alterarStatus(StatusOS.CONCLUIDA);
        if (os.getValorTotal().signum() == 0) {
            os.alterarStatus(StatusOS.FATURADA);
        }
        return OrdemServicoMapper.detalhe(os);
    }

    /** Entrega o veículo ao cliente (OS precisa estar FATURADA, isto é, paga). */
    @Transactional
    public OrdemServicoResponse entregar(Long id) {
        OrdemServico os = buscarEntidade(id);
        os.exigirStatus(StatusOS.FATURADA);
        os.alterarStatus(StatusOS.ENTREGUE);
        return OrdemServicoMapper.detalhe(os);
    }

    /**
     * Cancela a OS antes do faturamento. Peças já aplicadas voltam ao estoque (movimentação ESTORNO).
     * OS com pagamento registrado não pode ser cancelada (estorne o pagamento fora do sistema antes).
     */
    @Transactional
    public OrdemServicoResponse cancelar(Long id, String motivo) {
        OrdemServico os = buscarEntidade(id);
        if (!os.getPagamentos().isEmpty()) {
            throw new RegraNegocioException("A OS " + os.getNumero() + " já tem pagamento registrado e não pode "
                    + "ser cancelada");
        }
        os.alterarStatus(StatusOS.CANCELADA);
        os.setMotivoCancelamento(motivo.trim());

        for (ItemPeca item : os.itensPecaAprovados()) {
            if (item.isAplicado()) {
                estoqueService.registrarEstorno(item.getPeca().getId(), item.getQuantidade(), item.getId(),
                        "Estorno - OS " + os.getNumero() + " cancelada");
                item.desfazerAplicacao();
            }
        }
        return OrdemServicoMapper.detalhe(os);
    }

    public OrdemServicoResponse buscar(Long id) {
        return OrdemServicoMapper.detalhe(buscarEntidade(id));
    }

    public PageResponse<OrdemServicoResumoResponse> listar(OrdemServicoSpecs.OrdemServicoFiltro filtro,
                                                           Pageable pageable) {
        return PageResponse.of(repository.findAll(OrdemServicoSpecs.filtrar(filtro), pageable),
                OrdemServicoResumoResponse::de);
    }

    public OrdemServico buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> RecursoNaoEncontradoException.de("Ordem de serviço", id));
    }

    /** Formato ANO-SEQUENCIAL, ex.: 2026-000123. */
    private String gerarNumero() {
        return "%d-%06d".formatted(Year.now().getValue(), repository.proximoNumero());
    }
}
