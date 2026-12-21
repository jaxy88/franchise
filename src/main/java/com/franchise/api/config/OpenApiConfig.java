package com.franchise.api.config;


import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import io.swagger.v3.oas.models.servers.Server;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI franchiseOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Franchise API")
                        .description("API reactiva para administrar franquicias, sucursales y productos")
                        .version("v1"))
                .servers(List.of(new Server().url("/")));
    }
}
