package com.api.mecanica.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuração do JWT (api.security.jwt.*).
 *
 * @param secret            chave HMAC com no mínimo 32 caracteres (variável JWT_SECRET)
 * @param expiracaoMinutos  validade do token
 * @param issuer            emissor gravado no token
 */
@ConfigurationProperties(prefix = "api.security.jwt")
public record JwtProperties(String secret, long expiracaoMinutos, String issuer) {
}
