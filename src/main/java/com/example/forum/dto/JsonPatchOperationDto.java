package com.example.forum.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Операція часткового оновлення згідно зі стандартом RFC 6902 (JSON Patch)")
public class JsonPatchOperationDto {

    @Schema(description = "Тип операції (replace, remove)", example = "replace", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Поле 'op' є обов'язковим")
    private String op;

    @Schema(description = "JSON Pointer шлях до поля (/title або /content)", example = "/title", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Поле 'path' є обов'язковим")
    private String path;

    @Schema(description = "Нове значення поля", example = "Новий заголовок через RFC 6902")
    private String value;

    public String getOp() {
        return op;
    }

    public void setOp(String op) {
        this.op = op;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}