package com.oriontek.customers.shared.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI customerManagementOpenApi() {
        return new OpenAPI().info(new Info()
                .title("OrionTek Customer Management API")
                .description("Gestión de clientes de OrionTek y sus direcciones")
                .version("v1"));
    }
}
