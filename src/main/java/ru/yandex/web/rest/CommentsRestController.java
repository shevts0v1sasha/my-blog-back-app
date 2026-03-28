package ru.yandex.web.rest;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.yandex.dto.CommentResponse;
import ru.yandex.dto.UpdateCommentRequest;
import ru.yandex.service.CommentsService;
import ru.yandex.dto.CreateCommentRequest;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/posts/{postID}/comments")
@CrossOrigin(origins = "*")
public class CommentsRestController {

    private final CommentsService commentsService;

    public CommentsRestController(CommentsService commentsService) {
        this.commentsService = commentsService;
    }

    @GetMapping
    public ResponseEntity<List<CommentResponse>> getComments(@PathVariable("postID") Long postID) {
        List<CommentResponse> comments = commentsService.getComments(postID);
        return ResponseEntity.ok(comments);
    }

    @GetMapping("/{commentID}")
    public ResponseEntity<CommentResponse> getComment(@PathVariable("postID") Long postID,
                                                      @PathVariable("commentID") Long commentID) {
        CommentResponse comment = commentsService.getComment(postID, commentID);
        return ResponseEntity.ok(comment);
    }

    @PostMapping
    public ResponseEntity<CommentResponse> create(@PathVariable("postID") Long postID,
                                                  @Valid @RequestBody CreateCommentRequest request) {
        CommentResponse created = commentsService.create(postID, request);
        return ResponseEntity
                .created(URI.create("/api/posts/%d/comments/%d".formatted(postID, created.id())))
                .body(created);
    }

    @PutMapping("/{commentID}")
    public ResponseEntity<CommentResponse> update(@PathVariable("postID") Long postID,
                                                  @PathVariable("commentID") Long commentID,
                                                  @Valid @RequestBody UpdateCommentRequest request) {
        CommentResponse updated = commentsService.update(postID, commentID, request);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{commentID}")
    public ResponseEntity<Void> delete(@PathVariable("postID") Long postID,
                                       @PathVariable("commentID") Long commentID) {
        commentsService.delete(postID, commentID);
        return ResponseEntity.ok().build();
    }

}
