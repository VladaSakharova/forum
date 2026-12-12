package com.example.forum.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "Відповідь із підтримкою пагінації та метаданими сторінки")
public class PageResponse<T> {

    @Schema(description = "Список елементів поточної сторінки")
    private List<T> content;

    @Schema(description = "Номер поточної сторінки (починаючи з 0)", example = "0")
    private int page;

    @Schema(description = "Розмір сторінки", example = "5")
    private int size;

    @Schema(description = "Загальна кількість знайдених елементів", example = "2")
    private long totalElements;

    @Schema(description = "Загальна кількість сторінок", example = "1")
    private int totalPages;

    public PageResponse(List<T> content, int page, int size, long totalElements) {
        this.content = content;
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
        this.totalPages = size > 0 ? (int) Math.ceil((double) totalElements / size) : 0;
    }

    public List<T> getContent() {
        return content;
    }

    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }

    public long getTotalElements() {
        return totalElements;
    }

    public int getTotalPages() {
        return totalPages;
    }
}