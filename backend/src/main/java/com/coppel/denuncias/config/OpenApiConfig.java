package com.coppel.denuncias.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Documentacion interactiva disponible en /swagger-ui.html */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI portalDenunciasOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Portal de Denuncias - Grupo Coppel")
                        .version("1.0.0")
                        .description("API REST para el registro y seguimiento de denuncias"))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
