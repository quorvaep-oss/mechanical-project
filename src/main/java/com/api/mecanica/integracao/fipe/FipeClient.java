package com.api.mecanica.integracao.fipe;

import com.api.mecanica.config.CacheConfig;
import com.api.mecanica.integracao.IntegracaoExternaException;
import com.api.mecanica.integracao.IntegracaoProperties;
import com.api.mecanica.integracao.RestClients;
import com.api.mecanica.integracao.fipe.dto.FipeItem;
import com.api.mecanica.integracao.fipe.dto.FipeModelosResponse;
import com.api.mecanica.integracao.fipe.dto.FipeValor;
import com.api.mecanica.shared.exception.RecursoNaoEncontradoException;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.function.Supplier;

/**
 * Tabela FIPE, categoria caminhões (API pública parallelum.com.br).
 * As respostas ficam em cache porque mudam no máximo uma vez por mês.
 */
@Component
public class FipeClient {

    private static final String SERVICO = "Tabela FIPE";
    private static final ParameterizedTypeReference<List<FipeItem>> LISTA = new ParameterizedTypeReference<>() {
    };

    private final RestClient restClient;

    public FipeClient(IntegracaoProperties props) {
        this.restClient = RestClients.criar(props.fipe().url(), props.timeout());
    }

    @Cacheable(CacheConfig.FIPE_MARCAS)
    public List<FipeItem> marcas() {
        return chamar(() -> restClient.get().uri("/caminhoes/marcas").retrieve().body(LISTA));
    }

    @Cacheable(CacheConfig.FIPE_MODELOS)
    public List<FipeItem> modelos(String marca) {
        FipeModelosResponse resposta = chamar(() -> restClient.get()
                .uri("/caminhoes/marcas/{marca}/modelos", marca)
                .retrieve().body(FipeModelosResponse.class));
        return resposta == null || resposta.modelos() == null ? List.of() : resposta.modelos();
    }

    @Cacheable(CacheConfig.FIPE_ANOS)
    public List<FipeItem> anos(String marca, String modelo) {
        return chamar(() -> restClient.get()
                .uri("/caminhoes/marcas/{marca}/modelos/{modelo}/anos", marca, modelo)
                .retrieve().body(LISTA));
    }

    @Cacheable(CacheConfig.FIPE_VALOR)
    public FipeValor valor(String marca, String modelo, String ano) {
        return chamar(() -> restClient.get()
                .uri("/caminhoes/marcas/{marca}/modelos/{modelo}/anos/{ano}", marca, modelo, ano)
                .retrieve().body(FipeValor.class));
    }

    private <T> T chamar(Supplier<T> chamada) {
        try {
            T resultado = chamada.get();
            if (resultado == null) {
                throw new RecursoNaoEncontradoException("Nenhum dado encontrado na Tabela FIPE");
            }
            return resultado;
        } catch (HttpClientErrorException.NotFound ex) {
            throw new RecursoNaoEncontradoException("Item não encontrado na Tabela FIPE");
        } catch (RestClientException ex) {
            throw new IntegracaoExternaException(SERVICO, ex);
        }
    }
}
