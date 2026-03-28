package ru.yandex.repository;

import ru.yandex.dto.CommentResponse;

import java.util.List;
import java.util.Optional;

public interface CommentRepository {
    List<CommentResponse> findByPostId(Long postId);

    Optional<CommentResponse> findById(Long postId, Long commentId);

    CommentResponse create(Long postId, String text);

    Optional<CommentResponse> update(Long postId, Long commentId, String text);

    boolean delete(Long postId, Long commentId);
}
