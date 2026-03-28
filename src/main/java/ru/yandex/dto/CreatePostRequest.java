package ru.yandex.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CreatePostRequest(
        @NotBlank String title,
        @NotBlank String text,
        @NotNull List<String> tags
) {
}
