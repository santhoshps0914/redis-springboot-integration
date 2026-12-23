package com.example.productmanagement.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI productApi() {
        return new OpenAPI().info(new Info().title("Product Management API")
                .version("v1").description("REST API for creating, retrieving, updating and deleting products."));
    }
}
