
package com.ferreteria.apiferreteria.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI ferreteriaOpenAPI() {

        final String securitySchemeName = "bearerAuth";

        return new OpenAPI()

            .info(new Info()
                .title("API Ferretería")
                .description(
                    "API REST para el sistema de gestión y venta de artículos de una ferretería"
                )
                .version("1.0.0")
            )

            // Configuración de autenticación mediante JWT.
            .components(new Components()
                .addSecuritySchemes(
                    securitySchemeName,
                    new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                )
            )

            // Aplicar autenticación a las operaciones documentadas.
            .addSecurityItem(
                new SecurityRequirement()
                    .addList(securitySchemeName)
            );
    }
}
