package ru.yandex.dto;

public record CommentResponse(Long id,
                              String text,
                              Long postId) {
}
