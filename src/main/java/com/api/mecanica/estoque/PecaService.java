package com.api.mecanica.estoque;

import com.api.mecanica.estoque.dto.PecaRequest;
import com.api.mecanica.estoque.dto.PecaResponse;
import com.api.mecanica.shared.dto.PageResponse;
import com.api.mecanica.shared.exception.RecursoNaoEncontradoException;
import com.api.mecanica.shared.exception.RegraNegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PecaService {

    private final PecaRepository repository;

    @Transactional
    public PecaResponse criar(PecaRequest req) {
        String codigo = normalizarCodigo(req.codigo());
        if (repository.existsByCodigoIgnoreCase(codigo)) {
            throw new RegraNegocioException("Já existe uma peça com o código " + codigo);
        }
        Peca peca = new Peca();
        peca.setCodigo(codigo);
        preencher(peca, req);
        return PecaResponse.de(repository.save(peca));
    }

    @Transactional
    public PecaResponse atualizar(Long id, PecaRequest req) {
        Peca peca = buscarEntidade(id);
        String codigo = normalizarCodigo(req.codigo());
        if (repository.existsByCodigoIgnoreCaseAndIdNot(codigo, id)) {
            throw new RegraNegocioException("Já existe uma peça com o código " + codigo);
        }
        peca.setCodigo(codigo);
        preencher(peca, req);
        return PecaResponse.de(peca);
    }

    @Transactional
    public PecaResponse alterarAtivo(Long id, boolean ativo) {
        Peca peca = buscarEntidade(id);
        peca.setAtivo(ativo);
        return PecaResponse.de(peca);
    }

    public PecaResponse buscar(Long id) {
        return PecaResponse.de(buscarEntidade(id));
    }

    public PageResponse<PecaResponse> listar(String termo, Pageable pageable) {
        Page<Peca> pagina = StringUtils.hasText(termo)
                ? repository.findByCodigoContainingIgnoreCaseOrDescricaoContainingIgnoreCase(
                termo.trim(), termo.trim(), pageable)
                : repository.findAll(pageable);
        return PageResponse.of(pagina, PecaResponse::de);
    }

    public List<PecaResponse> listarAbaixoDoMinimo() {
        return repository.findAbaixoDoMinimo().stream().map(PecaResponse::de).toList();
    }

    public Peca buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> RecursoNaoEncontradoException.de("Peça", id));
    }

    public Peca buscarAtiva(Long id) {
        Peca peca = buscarEntidade(id);
        if (!peca.isAtivo()) {
            throw new RegraNegocioException("A peça " + peca.getCodigo() + " está inativa");
        }
        return peca;
    }

    private void preencher(Peca peca, PecaRequest req) {
        if (req.precoVenda().compareTo(req.precoCusto()) < 0) {
            throw new RegraNegocioException("O preço de venda não pode ser menor que o preço de custo");
        }
        peca.setDescricao(req.descricao().trim());
        peca.setMarca(req.marca());
        peca.setUnidade(req.unidade());
        peca.setPrecoCusto(req.precoCusto());
        peca.setPrecoVenda(req.precoVenda());
        peca.setEstoqueMinimo(req.estoqueMinimo());
    }

    private static String normalizarCodigo(String codigo) {
        return codigo.trim().toUpperCase();
    }
}
