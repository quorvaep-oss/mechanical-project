package com.api.mecanica.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Documentação OpenAPI. Swagger UI em /swagger-ui.html.
 * O botão "Authorize" aceita o token JWT obtido em POST /auth/login.
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "API Oficina Mecânica de Pesados",
                version = "v1",
                description = "Gestão de clientes, veículos (cavalos e implementos), ordens de serviço, "
                        + "orçamentos, estoque de peças e pagamentos."
        ),
        security = @SecurityRequirement(name = OpenApiConfig.BEARER)
)
@SecurityScheme(
        name = OpenApiConfig.BEARER,
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)
public class OpenApiConfig {

    public static final String BEARER = "bearerAuth";
}
