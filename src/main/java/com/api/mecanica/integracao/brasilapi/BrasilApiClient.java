package com.api.mecanica.integracao.brasilapi;

import com.api.mecanica.cliente.dto.EnderecoDto;
import com.api.mecanica.integracao.IntegracaoExternaException;
import com.api.mecanica.integracao.IntegracaoProperties;
import com.api.mecanica.integracao.RestClients;
import com.api.mecanica.shared.exception.RecursoNaoEncontradoException;
import com.api.mecanica.shared.exception.RegraNegocioException;
import com.api.mecanica.shared.validation.Documentos;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/** Consulta de CNPJ na BrasilAPI (https://brasilapi.com.br). */
@Component
public class BrasilApiClient {

    private final RestClient restClient;

    public BrasilApiClient(IntegracaoProperties props) {
        this.restClient = RestClients.criar(props.brasilapi().url(), props.timeout());
    }

    public ConsultaCnpjResponse consultarCnpj(String cnpj) {
        String documento = Documentos.normalizar(cnpj);
        if (!Documentos.cnpjValido(documento)) {
            throw new RegraNegocioException("CNPJ inválido: " + cnpj);
        }

        CnpjBrasilApiResponse r;
        try {
            r = restClient.get()
                    .uri("/cnpj/v1/{cnpj}", documento)
                    .retrieve()
                    .body(CnpjBrasilApiResponse.class);
        } catch (HttpClientErrorException ex) {
            if (ex.getStatusCode().value() == HttpStatus.NOT_FOUND.value()) {
                throw new RecursoNaoEncontradoException("CNPJ não encontrado na Receita: " + documento);
            }
            throw new IntegracaoExternaException("BrasilAPI", ex);
        } catch (RestClientException ex) {
            throw new IntegracaoExternaException("BrasilAPI", ex);
        }

        if (r == null) {
            throw new RecursoNaoEncontradoException("CNPJ não encontrado na Receita: " + documento);
        }
        EnderecoDto endereco = new EnderecoDto(r.cep(), r.logradouro(), r.numero(), r.complemento(),
                r.bairro(), r.municipio(), r.uf());
        return new ConsultaCnpjResponse(documento, r.razaoSocial(), r.nomeFantasia(),
                r.situacaoCadastral(), r.telefone(), r.email(), endereco);
    }
}
