package com.aegispay.core.common;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {



    @Bean
    public OpenAPI aegisPayOpenAPI() {
        final String securitySchemeName = "bearerAuth";

        final String bearerScheme = "bearerAuth";
        final String apiKeyScheme = "apiKeyAuth";

        return new OpenAPI()
                .info(new Info()
                        .title("AegisPay Core API")
                        .description("Payment Infrastructure Platform — Core Banking, Merchant & Processing APIs")
                        .version("v1.0"))
                .addSecurityItem(new SecurityRequirement().addList(bearerScheme))
                .addSecurityItem(new SecurityRequirement().addList(apiKeyScheme))
                .components(new Components()
                        .addSecuritySchemes(bearerScheme, new SecurityScheme()
                                .name(bearerScheme)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT"))
                        .addSecuritySchemes(apiKeyScheme, new SecurityScheme()
                                .name("X-API-Key")
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.HEADER)));
    }
}