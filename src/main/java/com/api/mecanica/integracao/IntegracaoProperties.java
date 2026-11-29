package com.api.mecanica.integracao;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/** URLs e timeout das APIs externas (api.integracao.*). */
@ConfigurationProperties(prefix = "api.integracao")
public record IntegracaoProperties(
        Duration timeout,
        Servico viacep,
        Servico brasilapi,
        Servico fipe
) {

    public record Servico(String url) {
    }
}
