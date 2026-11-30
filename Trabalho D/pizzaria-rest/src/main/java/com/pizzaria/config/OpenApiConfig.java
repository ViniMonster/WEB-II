package com.pizzaria.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI pizzariaOpenAPI() {
        return new OpenAPI()
                .info(new Info().title("Pizzaria REST - Trabalho D").version("2.0")
                        .description("Clientes, pedidos, cardápio e usuários. Use Authorize com o seu login. "
                                + "ADMIN pode cadastrar e alterar. LEITOR pode consultar clientes, pedidos e pizzas."))
                .components(new Components().addSecuritySchemes("basicAuth",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("basic")))
                .addSecurityItem(new SecurityRequirement().addList("basicAuth"));
    }
}
