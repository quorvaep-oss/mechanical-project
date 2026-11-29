package com.api.mecanica.cliente;

import com.api.mecanica.cliente.dto.ClienteRequest;
import com.api.mecanica.cliente.dto.ClienteResponse;
import com.api.mecanica.shared.dto.PageResponse;
import com.api.mecanica.shared.exception.RecursoNaoEncontradoException;
import com.api.mecanica.shared.exception.RegraNegocioException;
import com.api.mecanica.shared.validation.Documentos;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClienteService {

    private final ClienteRepository repository;

    @Transactional
    public ClienteResponse criar(ClienteRequest req) {
        String documento = validarDocumento(req);
        if (repository.existsByCpfCnpj(documento)) {
            throw new RegraNegocioException("Já existe um cliente com o CPF/CNPJ " + documento);
        }
        Cliente cliente = new Cliente();
        preencher(cliente, req, documento);
        return ClienteResponse.de(repository.save(cliente));
    }

    @Transactional
    public ClienteResponse atualizar(Long id, ClienteRequest req) {
        Cliente cliente = buscarEntidade(id);
        String documento = validarDocumento(req);
        if (repository.existsByCpfCnpjAndIdNot(documento, id)) {
            throw new RegraNegocioException("Já existe um cliente com o CPF/CNPJ " + documento);
        }
        preencher(cliente, req, documento);
        return ClienteResponse.de(cliente);
    }

    @Transactional
    public ClienteResponse inativar(Long id) {
        Cliente cliente = buscarEntidade(id);
        cliente.setAtivo(false);
        return ClienteResponse.de(cliente);
    }

    @Transactional
    public ClienteResponse ativar(Long id) {
        Cliente cliente = buscarEntidade(id);
        cliente.setAtivo(true);
        return ClienteResponse.de(cliente);
    }

    public ClienteResponse buscar(Long id) {
        return ClienteResponse.de(buscarEntidade(id));
    }

    public PageResponse<ClienteResponse> listar(String termo, Pageable pageable) {
        Page<Cliente> pagina;
        if (StringUtils.hasText(termo)) {
            String busca = termo.trim();
            pagina = repository.findByNomeContainingIgnoreCaseOrCpfCnpjContaining(
                    busca, Documentos.normalizar(busca), pageable);
        } else {
            pagina = repository.findAll(pageable);
        }
        return PageResponse.of(pagina, ClienteResponse::de);
    }

    public Cliente buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> RecursoNaoEncontradoException.de("Cliente", id));
    }

    /** Usado ao abrir OS e cadastrar veículos: cliente precisa estar ativo. */
    public Cliente buscarAtivo(Long id) {
        Cliente cliente = buscarEntidade(id);
        if (!cliente.isAtivo()) {
            throw new RegraNegocioException("O cliente " + cliente.getNome() + " está inativo");
        }
        return cliente;
    }

    private String validarDocumento(ClienteRequest req) {
        String documento = Documentos.normalizar(req.cpfCnpj());
        if (req.tipoPessoa() == TipoPessoa.PF && !Documentos.isCpf(documento)) {
            throw new RegraNegocioException("Pessoa física deve informar um CPF");
        }
        if (req.tipoPessoa() == TipoPessoa.PJ && !Documentos.isCnpj(documento)) {
            throw new RegraNegocioException("Pessoa jurídica deve informar um CNPJ");
        }
        return documento;
    }

    private void preencher(Cliente cliente, ClienteRequest req, String documento) {
        cliente.setTipoPessoa(req.tipoPessoa());
        cliente.setNome(req.nome().trim());
        cliente.setCpfCnpj(documento);
        cliente.setTelefone(req.telefone());
        cliente.setEmail(req.email() == null ? null : req.email().trim().toLowerCase());
        cliente.setEndereco(req.endereco() == null ? null : req.endereco().paraEntidade());
    }
}
