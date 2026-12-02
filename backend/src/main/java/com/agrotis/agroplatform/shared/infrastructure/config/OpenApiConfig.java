package com.agrotis.agroplatform.shared.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI agroPlatformOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Agro Platform API")
                .version("v1")
                .description("API da plataforma de cadastros agrícolas"));
    }
}
