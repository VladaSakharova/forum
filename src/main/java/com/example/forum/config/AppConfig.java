package com.example.forum.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Bean
    public ForumSettings forumSettings() {
        return new ForumSettings("Форум (RESTful API)");
    }

    @Bean
    public OpenAPI forumOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Forum RESTful API")
                        .description("Документація REST API для вебсервісу «Форум» (Лабораторна робота №4)")
                        .version("1.0.0"));
    }
}