package com.library.borrowservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI borrowServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Borrow Service API")
                        .description("API Documentation for Borrow Service")
                        .version("1.0.0"));
    }
}
