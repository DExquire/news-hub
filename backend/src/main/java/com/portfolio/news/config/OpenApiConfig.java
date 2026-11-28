package com.portfolio.news.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI newsHubOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("News Hub API")
                .version("1.0.0")
                .description("REST API for managing editorial articles, categories and publishing workflow.")
                .license(new License().name("MIT")));
    }
}
