package ru.yandex.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.yandex.dto.CommentResponse;
import ru.yandex.dto.CreateCommentRequest;
import ru.yandex.dto.UpdateCommentRequest;
import ru.yandex.model.Post;
import ru.yandex.repository.CommentRepository;
import ru.yandex.repository.PostRepository;

import java.util.List;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class CommentsService {
    private final CommentRepository commentRepository;
    private final PostRepository postRepository;

    public CommentsService(CommentRepository commentRepository, PostRepository postRepository) {
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
    }

    public List<CommentResponse> getComments(Long postId) {
        return commentRepository.findByPostId(postId);
    }

    public CommentResponse getComment(Long postId, Long commentId) {
        return commentRepository.findById(postId, commentId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Comment not found"));
    }

    @Transactional
    public CommentResponse create(CreateCommentRequest request) {
        Post post = postRepository.findById(request.postId())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Post not found"));

        CommentResponse created = commentRepository.create(post.getId(), request.text());
        postRepository.incrementCommentsCount(post.getId());
        return created;
    }

    public CommentResponse update(Long postId, Long commentId, UpdateCommentRequest request) {
        if (!postId.equals(request.postId())) {
            throw new ResponseStatusException(BAD_REQUEST, "Path postId must match request postId");
        }
        if (!commentId.equals(request.id())) {
            throw new ResponseStatusException(BAD_REQUEST, "Path commentId must match request id");
        }

        return commentRepository.update(postId, commentId, request.text())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Comment not found"));
    }

    public void delete(Long postId, Long commentId) {
        boolean deleted = commentRepository.delete(postId, commentId);
        if (!deleted) {
            throw new ResponseStatusException(NOT_FOUND, "Comment not found");
        }
        postRepository.decrementCommentsCount(postId);
    }
}
