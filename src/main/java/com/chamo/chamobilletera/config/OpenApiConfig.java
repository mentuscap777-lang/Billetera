package com.chamo.chamobilletera.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI chamoBilleteraOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("ChamoBilletera API")
                        .description("REST API for a virtual wallet")
                        .version("1.0.0"));
    }
}
