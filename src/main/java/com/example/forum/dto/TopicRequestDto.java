package com.example.forum.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Модель запиту для створення або повного оновлення теми форуму")
public class TopicRequestDto {

    @Schema(description = "Заголовок теми", example = "Архітектура REST API у Spring Boot", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Назва теми не може бути порожньою")
    @Size(min = 3, max = 150, message = "Назва теми має містити від 3 до 150 символів")
    private String title;

    @Schema(description = "Детальний опис теми", example = "Обговорюємо принципи REST та методи HTTP")
    @Size(max = 1000, message = "Опис не може перевищувати 1000 символів")
    private String content;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}