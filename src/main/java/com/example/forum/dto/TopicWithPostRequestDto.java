package com.example.forum.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Модель запиту для транзакційного створення теми разом із першим дописом")
public class TopicWithPostRequestDto {

    @Schema(description = "Заголовок теми", example = "Транзакції у Spring JDBC")
    @NotBlank(message = "Назва теми не може бути порожньою")
    @Size(min = 3, max = 150, message = "Назва теми має містити від 3 до 150 символів")
    private String title;

    @Schema(description = "Опис теми", example = "Демонстрація роботи @Transactional при записі у дві таблиці")
    @Size(max = 1000, message = "Опис не може перевищувати 1000 символів")
    private String content;

    @Schema(description = "Автор першого допису", example = "Влада")
    @NotBlank(message = "Ім'я автора не може бути порожнім")
    private String author;

    @Schema(description = "Текст першого допису", example = "Цей допис створюється в одній транзакції разом із темою.")
    @NotBlank(message = "Текст допису не може бути порожнім")
    private String initialMessage;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getInitialMessage() { return initialMessage; }
    public void setInitialMessage(String initialMessage) { this.initialMessage = initialMessage; }
}