package ru.yandex.service;

import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import ru.yandex.dto.CommentResponse;
import ru.yandex.dto.CreateCommentRequest;
import ru.yandex.dto.UpdateCommentRequest;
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
        ensurePostExists(postId);
        return commentRepository.findByPostId(postId);
    }

    public CommentResponse getComment(Long postId, Long commentId) {
        ensurePostExists(postId);
        return commentRepository.findById(postId, commentId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Comment not found"));
    }

    public CommentResponse create(Long postId, CreateCommentRequest request) {
        if (!postId.equals(request.postId())) {
            throw new ResponseStatusException(BAD_REQUEST, "Path postId must match request postId");
        }
        ensurePostExists(postId);

        CommentResponse created = commentRepository.create(postId, request.text());
        postRepository.incrementCommentsCount(postId);
        return created;
    }

    public CommentResponse update(Long postId, Long commentId, UpdateCommentRequest request) {
        if (!postId.equals(request.postId())) {
            throw new ResponseStatusException(BAD_REQUEST, "Path postId must match request postId");
        }
        if (!commentId.equals(request.id())) {
            throw new ResponseStatusException(BAD_REQUEST, "Path commentId must match request id");
        }
        ensurePostExists(postId);

        return commentRepository.update(postId, commentId, request.text())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Comment not found"));
    }

    public void delete(Long postId, Long commentId) {
        ensurePostExists(postId);
        boolean deleted = commentRepository.delete(postId, commentId);
        if (!deleted) {
            throw new ResponseStatusException(NOT_FOUND, "Comment not found");
        }
        postRepository.decrementCommentsCount(postId);
    }

    private void ensurePostExists(Long postId) {
        if (postRepository.findById(postId).isEmpty()) {
            throw new ResponseStatusException(NOT_FOUND, "Post not found");
        }
    }
}
