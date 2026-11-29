package com.api.mecanica.catalogo;

import com.api.mecanica.catalogo.dto.ServicoRequest;
import com.api.mecanica.catalogo.dto.ServicoResponse;
import com.api.mecanica.shared.dto.PageResponse;
import com.api.mecanica.shared.exception.RecursoNaoEncontradoException;
import com.api.mecanica.shared.exception.RegraNegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ServicoService {

    private final ServicoRepository repository;

    @Transactional
    public ServicoResponse criar(ServicoRequest req) {
        String descricao = req.descricao().trim();
        if (repository.existsByDescricaoIgnoreCase(descricao)) {
            throw new RegraNegocioException("Já existe um serviço com a descrição \"" + descricao + "\"");
        }
        Servico servico = new Servico();
        preencher(servico, req);
        return ServicoResponse.de(repository.save(servico));
    }

    @Transactional
    public ServicoResponse atualizar(Long id, ServicoRequest req) {
        Servico servico = buscarEntidade(id);
        if (repository.existsByDescricaoIgnoreCaseAndIdNot(req.descricao().trim(), id)) {
            throw new RegraNegocioException("Já existe um serviço com a descrição \"" + req.descricao() + "\"");
        }
        preencher(servico, req);
        return ServicoResponse.de(servico);
    }

    /** Inativa sem apagar: OS antigas continuam apontando para o serviço. */
    @Transactional
    public ServicoResponse alterarAtivo(Long id, boolean ativo) {
        Servico servico = buscarEntidade(id);
        servico.setAtivo(ativo);
        return ServicoResponse.de(servico);
    }

    public ServicoResponse buscar(Long id) {
        return ServicoResponse.de(buscarEntidade(id));
    }

    public PageResponse<ServicoResponse> listar(CategoriaServico categoria, String termo, Pageable pageable) {
        boolean temTermo = StringUtils.hasText(termo);
        Page<Servico> pagina;
        if (categoria != null && temTermo) {
            pagina = repository.findByCategoriaAndDescricaoContainingIgnoreCase(categoria, termo.trim(), pageable);
        } else if (categoria != null) {
            pagina = repository.findByCategoria(categoria, pageable);
        } else if (temTermo) {
            pagina = repository.findByDescricaoContainingIgnoreCase(termo.trim(), pageable);
        } else {
            pagina = repository.findAll(pageable);
        }
        return PageResponse.of(pagina, ServicoResponse::de);
    }

    public Servico buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> RecursoNaoEncontradoException.de("Serviço", id));
    }

    public Servico buscarAtivo(Long id) {
        Servico servico = buscarEntidade(id);
        if (!servico.isAtivo()) {
            throw new RegraNegocioException("O serviço \"" + servico.getDescricao() + "\" está inativo");
        }
        return servico;
    }

    private void preencher(Servico s, ServicoRequest req) {
        s.setDescricao(req.descricao().trim());
        s.setCategoria(req.categoria());
        s.setTempoPadraoHoras(req.tempoPadraoHoras());
        s.setValorPadrao(req.valorPadrao());
    }
}
