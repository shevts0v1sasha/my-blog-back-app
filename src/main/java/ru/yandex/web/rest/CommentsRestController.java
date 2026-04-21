package ru.yandex.web.rest;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.yandex.dto.CommentResponse;
import ru.yandex.dto.CreateCommentRequest;
import ru.yandex.dto.UpdateCommentRequest;
import ru.yandex.service.CommentsService;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.List;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

@RestController
@RequestMapping("/api/posts/{postID}/comments")
@CrossOrigin(origins = "*")
public class CommentsRestController {

    private final CommentsService commentsService;

    public CommentsRestController(CommentsService commentsService) {
        this.commentsService = commentsService;
    }

    @GetMapping
    public ResponseEntity<List<CommentResponse>> getComments(@PathVariable Long postID) {
        List<CommentResponse> comments = commentsService.getComments(postID);
        return ResponseEntity.ok(comments);
    }

    @GetMapping("/{commentID}")
    public ResponseEntity<CommentResponse> getComment(@PathVariable Long postID,
                                                      @PathVariable Long commentID) {
        CommentResponse comment = commentsService.getComment(postID, commentID);
        return ResponseEntity.ok(comment);
    }

    @PostMapping
    public ResponseEntity<CommentResponse> create(@PathVariable("postID") Long postID,
                                                  @Valid @RequestBody CreateCommentRequest request) {
        if (!postID.equals(request.postId())) {
            throw new ResponseStatusException(BAD_REQUEST, "Path postId must match request postId");
        }
        CommentResponse created = commentsService.create(request);
        return ResponseEntity
                .created(URI.create("/api/posts/%d/comments/%d".formatted(request.postId(), created.id())))
                .body(created);
    }

    @PutMapping("/{commentID}")
    public ResponseEntity<CommentResponse> update(@PathVariable Long postID,
                                                  @PathVariable Long commentID,
                                                  @Valid @RequestBody UpdateCommentRequest request) {
        CommentResponse updated = commentsService.update(postID, commentID, request);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{commentID}")
    public ResponseEntity<Void> delete(@PathVariable Long postID,
                                       @PathVariable Long commentID) {
        commentsService.delete(postID, commentID);
        return ResponseEntity.noContent().build();
    }

}
