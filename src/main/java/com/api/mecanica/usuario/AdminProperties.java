package com.api.mecanica.usuario;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Dados do administrador criado na primeira inicialização (api.admin.*).
 * Em produção, defina ADMIN_EMAIL e ADMIN_PASSWORD por variável de ambiente.
 */
@ConfigurationProperties(prefix = "api.admin")
public record AdminProperties(String nome, String email, String senha) {
}
