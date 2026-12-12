package com.example.forum.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Модель запиту для створення нового допису в темі")
public class PostRequestDto {

    @Schema(description = "Текст допису", example = "Чудова стаття, дякую!", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Текст допису не може бути порожнім")
    private String content;

    @Schema(description = "Ім'я автора допису", example = "Студент ІА-42", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Ім'я автора є обов'язковим")
    private String author;

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }
}