package ru.yandex.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record UpdatePostRequest(
        @NotNull Long id,
        @NotBlank String title,
        @NotBlank String text,
        @NotNull List<String> tags
) {
}
