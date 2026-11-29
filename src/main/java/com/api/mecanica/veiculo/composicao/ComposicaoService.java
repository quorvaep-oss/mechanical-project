package com.api.mecanica.veiculo.composicao;

import com.api.mecanica.cliente.Cliente;
import com.api.mecanica.cliente.ClienteService;
import com.api.mecanica.shared.dto.PageResponse;
import com.api.mecanica.shared.exception.RecursoNaoEncontradoException;
import com.api.mecanica.shared.exception.RegraNegocioException;
import com.api.mecanica.veiculo.Veiculo;
import com.api.mecanica.veiculo.VeiculoService;
import com.api.mecanica.veiculo.composicao.dto.ComposicaoRequest;
import com.api.mecanica.veiculo.composicao.dto.ComposicaoResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ComposicaoService {

    private final ComposicaoRepository repository;
    private final ClienteService clienteService;
    private final VeiculoService veiculoService;

    /**
     * Regras:
     * <ul>
     *   <li>posições sem repetição, começando em 1 e sem buracos</li>
     *   <li>posição 1 = cavalo; sequência compatível com o tipo (ex.: bitrem = cavalo + 2 SR)</li>
     *   <li>todas as unidades do mesmo cliente, ativas</li>
     *   <li>um veículo não pode estar em duas composições ativas</li>
     * </ul>
     */
    @Transactional
    public ComposicaoResponse montar(ComposicaoRequest req) {
        Cliente cliente = clienteService.buscarAtivo(req.clienteId());

        List<ComposicaoRequest.Unidade> ordenadas = req.unidades().stream()
                .sorted(Comparator.comparing(ComposicaoRequest.Unidade::posicao))
                .toList();
        validarPosicoes(ordenadas);

        Set<Long> idsVistos = new HashSet<>();
        Composicao composicao = new Composicao();
        composicao.setCliente(cliente);
        composicao.setTipo(req.tipo());
        composicao.setDescricao(req.descricao());
        composicao.setDataMontagem(req.dataMontagem() == null ? LocalDate.now() : req.dataMontagem());

        for (ComposicaoRequest.Unidade unidade : ordenadas) {
            if (!idsVistos.add(unidade.veiculoId())) {
                throw new RegraNegocioException("O veículo " + unidade.veiculoId() + " foi informado mais de uma vez");
            }
            Veiculo veiculo = veiculoService.buscarAtivoDoCliente(unidade.veiculoId(), cliente.getId());
            if (repository.veiculoEmComposicaoAtiva(veiculo.getId())) {
                throw new RegraNegocioException("O veículo " + veiculo.getPlaca()
                        + " já faz parte de outra composição ativa. Desmonte-a antes.");
            }
            composicao.adicionarUnidade(veiculo, unidade.posicao());
        }

        String erro = req.tipo().validar(composicao.getUnidades().stream()
                .map(u -> u.getVeiculo().getTipo()).toList());
        if (erro != null) {
            throw new RegraNegocioException(erro);
        }
        return ComposicaoResponse.de(repository.save(composicao));
    }

    @Transactional
    public ComposicaoResponse desmontar(Long id) {
        Composicao composicao = buscarEntidade(id);
        if (!composicao.isAtiva()) {
            throw new RegraNegocioException("Esta composição já está desmontada");
        }
        composicao.desmontar();
        return ComposicaoResponse.de(composicao);
    }

    public ComposicaoResponse buscar(Long id) {
        return ComposicaoResponse.de(buscarEntidade(id));
    }

    public ComposicaoResponse buscarAtivaDoVeiculo(Long veiculoId) {
        return repository.findAtivaPorVeiculo(veiculoId)
                .map(ComposicaoResponse::de)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "O veículo " + veiculoId + " não está em nenhuma composição ativa"));
    }

    public PageResponse<ComposicaoResponse> listar(Long clienteId, boolean somenteAtivas, Pageable pageable) {
        Page<Composicao> pagina;
        if (clienteId == null) {
            pagina = repository.findAll(pageable);
        } else if (somenteAtivas) {
            pagina = repository.findByClienteIdAndAtivaTrue(clienteId, pageable);
        } else {
            pagina = repository.findByClienteId(clienteId, pageable);
        }
        return PageResponse.of(pagina, ComposicaoResponse::de);
    }

    public Composicao buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> RecursoNaoEncontradoException.de("Composição", id));
    }

    private void validarPosicoes(List<ComposicaoRequest.Unidade> ordenadas) {
        for (int i = 0; i < ordenadas.size(); i++) {
            if (ordenadas.get(i).posicao() != i + 1) {
                throw new RegraNegocioException("As posições devem ser 1, 2, 3... sem repetição nem buracos");
            }
        }
    }
}
