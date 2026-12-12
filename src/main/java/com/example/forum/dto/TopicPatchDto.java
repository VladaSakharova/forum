package com.example.forum.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

@Schema(description = "Модель для часткового оновлення теми (RFC 7386 JSON Merge Patch)")
public class TopicPatchDto {

    @Schema(description = "Новий заголовок теми (передається лише якщо потрібно змінити)", example = "Оновлена назва теми")
    @Size(min = 3, max = 150, message = "Назва теми має містити від 3 до 150 символів")
    private String title;

    @Schema(description = "Новий опис теми (передається лише якщо потрібно змінити)", example = "Оновлений текст опису")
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