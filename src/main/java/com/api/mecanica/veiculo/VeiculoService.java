package com.api.mecanica.veiculo;

import com.api.mecanica.cliente.Cliente;
import com.api.mecanica.cliente.ClienteService;
import com.api.mecanica.shared.dto.PageResponse;
import com.api.mecanica.shared.exception.RecursoNaoEncontradoException;
import com.api.mecanica.shared.exception.RegraNegocioException;
import com.api.mecanica.shared.validation.PlacaValidator;
import com.api.mecanica.veiculo.dto.VeiculoRequest;
import com.api.mecanica.veiculo.composicao.ComposicaoRepository;
import com.api.mecanica.veiculo.dto.VeiculoResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VeiculoService {

    private final VeiculoRepository repository;
    private final ClienteService clienteService;
    private final ComposicaoRepository composicaoRepository;

    @Transactional
    public VeiculoResponse criar(VeiculoRequest req) {
        String placa = PlacaValidator.normalizar(req.placa());
        if (repository.existsByPlaca(placa)) {
            throw new RegraNegocioException("Já existe um veículo com a placa " + placa);
        }
        Veiculo veiculo = new Veiculo();
        veiculo.setCliente(clienteService.buscarAtivo(req.clienteId()));
        veiculo.setPlaca(placa);
        preencher(veiculo, req);
        veiculo.atualizarKm(req.kmAtual());
        return VeiculoResponse.de(repository.save(veiculo));
    }

    @Transactional
    public VeiculoResponse atualizar(Long id, VeiculoRequest req) {
        Veiculo veiculo = buscarEntidade(id);
        String placa = PlacaValidator.normalizar(req.placa());
        if (repository.existsByPlacaAndIdNot(placa, id)) {
            throw new RegraNegocioException("Já existe um veículo com a placa " + placa);
        }
        if (!veiculo.getCliente().getId().equals(req.clienteId())) {
            trocarProprietario(veiculo, clienteService.buscarAtivo(req.clienteId()));
        }
        veiculo.setPlaca(placa);
        preencher(veiculo, req);
        veiculo.atualizarKm(req.kmAtual());
        return VeiculoResponse.de(veiculo);
    }

    @Transactional
    public VeiculoResponse atualizarKm(Long id, Long km) {
        Veiculo veiculo = buscarEntidade(id);
        veiculo.atualizarKm(km);
        return VeiculoResponse.de(veiculo);
    }

    @Transactional
    public VeiculoResponse inativar(Long id) {
        Veiculo veiculo = buscarEntidade(id);
        garantirForaDeComposicao(veiculo, "inativar");
        veiculo.setAtivo(false);
        return VeiculoResponse.de(veiculo);
    }

    @Transactional
    public VeiculoResponse ativar(Long id) {
        Veiculo veiculo = buscarEntidade(id);
        veiculo.setAtivo(true);
        return VeiculoResponse.de(veiculo);
    }

    public VeiculoResponse buscar(Long id) {
        return VeiculoResponse.de(buscarEntidade(id));
    }

    public VeiculoResponse buscarPorPlaca(String placa) {
        String normalizada = PlacaValidator.normalizar(placa);
        return repository.findByPlaca(normalizada)
                .map(VeiculoResponse::de)
                .orElseThrow(() -> RecursoNaoEncontradoException.de("Veículo com placa", normalizada));
    }

    public PageResponse<VeiculoResponse> listar(Long clienteId, Pageable pageable) {
        Page<Veiculo> pagina = clienteId == null
                ? repository.findAll(pageable)
                : repository.findByClienteId(clienteId, pageable);
        return PageResponse.of(pagina, VeiculoResponse::de);
    }

    public Veiculo buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> RecursoNaoEncontradoException.de("Veículo", id));
    }

    /** Usado pela OS e pela composição: o veículo precisa estar ativo e ser do cliente. */
    public Veiculo buscarAtivoDoCliente(Long veiculoId, Long clienteId) {
        Veiculo veiculo = buscarEntidade(veiculoId);
        if (!veiculo.isAtivo()) {
            throw new RegraNegocioException("O veículo " + veiculo.getPlaca() + " está inativo");
        }
        if (!veiculo.getCliente().getId().equals(clienteId)) {
            throw new RegraNegocioException("O veículo " + veiculo.getPlaca() + " não pertence ao cliente informado");
        }
        return veiculo;
    }

    private void trocarProprietario(Veiculo veiculo, Cliente novoCliente) {
        garantirForaDeComposicao(veiculo, "trocar o proprietário de");
        veiculo.setCliente(novoCliente);
    }

    private void garantirForaDeComposicao(Veiculo veiculo, String acao) {
        if (composicaoRepository.veiculoEmComposicaoAtiva(veiculo.getId())) {
            throw new RegraNegocioException("Não é possível " + acao + " o veículo " + veiculo.getPlaca()
                    + " enquanto ele estiver em uma composição ativa");
        }
    }

    private void preencher(Veiculo v, VeiculoRequest req) {
        v.setTipo(req.tipo());
        v.setMarca(req.marca().trim());
        v.setModelo(req.modelo().trim());
        v.setCodigoFipe(req.codigoFipe());
        v.setAnoFabricacao(req.anoFabricacao());
        v.setAnoModelo(req.anoModelo());
        v.setChassi(req.chassi() == null ? null : req.chassi().trim().toUpperCase());
        v.setRenavam(req.renavam());
        v.setEixos(req.eixos());
    }
}
