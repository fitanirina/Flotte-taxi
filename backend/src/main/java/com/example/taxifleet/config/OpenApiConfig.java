package com.example.taxifleet.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Documentation OpenAPI (Swagger UI disponible sur /swagger-ui/index.html). */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI taxiFleetOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("API Gestion de flotte de taxis")
                .description("API REST de l'application de gestion de flotte de taxis "
                        + "(Spring Boot + Angular). Toutes les routes commencent par /api/v1.")
                .version("v1"));
    }
}
