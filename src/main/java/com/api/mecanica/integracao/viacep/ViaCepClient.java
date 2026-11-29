package com.api.mecanica.integracao.viacep;

import com.api.mecanica.cliente.dto.EnderecoDto;
import com.api.mecanica.integracao.IntegracaoExternaException;
import com.api.mecanica.integracao.IntegracaoProperties;
import com.api.mecanica.integracao.RestClients;
import com.api.mecanica.shared.exception.RecursoNaoEncontradoException;
import com.api.mecanica.shared.exception.RegraNegocioException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Consulta de endereço por CEP no ViaCEP (https://viacep.com.br).
 * Converte a resposta externa no nosso EnderecoDto: o resto do sistema
 * não depende do formato do ViaCEP.
 */
@Component
public class ViaCepClient {

    private final RestClient restClient;

    public ViaCepClient(IntegracaoProperties props) {
        this.restClient = RestClients.criar(props.viacep().url(), props.timeout());
    }

    public EnderecoDto buscarPorCep(String cep) {
        String cepLimpo = cep == null ? "" : cep.replaceAll("\\D", "");
        if (cepLimpo.length() != 8) {
            throw new RegraNegocioException("CEP deve ter 8 dígitos");
        }

        ViaCepResponse resposta;
        try {
            resposta = restClient.get()
                    .uri("/{cep}/json/", cepLimpo)
                    .retrieve()
                    .body(ViaCepResponse.class);
        } catch (RestClientException ex) {
            throw new IntegracaoExternaException("ViaCEP", ex);
        }

        if (resposta == null || resposta.naoEncontrado()) {
            throw new RecursoNaoEncontradoException("CEP não encontrado: " + cepLimpo);
        }
        return new EnderecoDto(cepLimpo, resposta.logradouro(), null, resposta.complemento(),
                resposta.bairro(), resposta.localidade(), resposta.uf());
    }
}
