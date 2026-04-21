package ru.yandex.web.rest;

import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.yandex.dto.CreatePostRequest;
import ru.yandex.dto.PostListResponse;
import ru.yandex.dto.UpdatePostRequest;
import ru.yandex.model.Post;
import ru.yandex.service.PostService;

import java.io.IOException;
import java.net.URI;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/posts")
@CrossOrigin(origins = "*")
public class PostRestController {

    private final PostService postService;

    public PostRestController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping
    public ResponseEntity<PostListResponse> get(@RequestParam(value = "search", required = false) String search,
                                                @RequestParam(value = "pageNumber", required = false) Integer pageNumber,
                                                @RequestParam(value = "pageSize", required = false) Integer pageSize) {
        return ResponseEntity.ok(postService.get(search, pageNumber, pageSize));
    }

    @PostMapping("/{id}")
    public ResponseEntity<Post> findById(@PathVariable Long id) {
        return ResponseEntity.ok(postService.findById(id));
    }

    @PostMapping
    public ResponseEntity<Post> create(@Valid @RequestBody CreatePostRequest request) {
        Post post = postService.create(request);
        return ResponseEntity
                .created(URI.create("/api/posts/%d".formatted(post.getId())))
                .body(post);

    }

    @PutMapping("/{id}")
    public ResponseEntity<Post> update(@PathVariable Long id,
                                       @Valid @RequestBody UpdatePostRequest post) {
        if (!id.equals(post.id())) {
            throw new ResponseStatusException(BAD_REQUEST, "Path id must match request id");
        }
        Post updated = postService.update(post);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        postService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/likes")
    public ResponseEntity<Integer> incrementLikes(@PathVariable Long id) {
        Integer likes = postService.incrementLikes(id);
        return ResponseEntity.ok(likes);
    }

    @PutMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> updateImage(@PathVariable Long id,
                                            @RequestPart("image") MultipartFile image) {
        if (image == null || image.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        byte[] bytes;
        try {
            bytes = image.getBytes();
        } catch (IOException e) {
            throw new ResponseStatusException(BAD_REQUEST, "Invalid image payload", e);
        }
        postService.updateImage(id, bytes);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/image")
    public ResponseEntity<byte[]> getImage(@PathVariable Long id) {
        byte[] image = postService.getImage(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(image);
    }
}
