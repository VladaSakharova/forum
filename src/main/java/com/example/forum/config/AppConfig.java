package com.example.forum.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {
    @Bean
    public ForumSettings forumSettings() {
        return new ForumSettings("Форум");
    }
}