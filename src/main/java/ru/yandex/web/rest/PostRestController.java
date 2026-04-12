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

import java.net.URI;
import java.util.Objects;

@RestController
@RequestMapping("/api/posts")
@CrossOrigin(origins = "*")
public class PostRestController {

    private final PostService postService;

    public PostRestController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping
    public ResponseEntity<PostListResponse> get(@RequestParam("search") String search,
                                @RequestParam("pageNumber") Integer pageNumber,
                                @RequestParam("pageSize") Integer pageSize) {
        return ResponseEntity.ok(postService.get(search, pageNumber, pageSize));
    }

    @PostMapping("/{id}")
    public ResponseEntity<Post> findById(@PathVariable("id") Long id) {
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
    public ResponseEntity<Post> update(@PathVariable("id") Long id,
                                       @Valid @RequestBody UpdatePostRequest post) {
        Post updated = postService.update(id, post);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        postService.delete(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/likes")
    public ResponseEntity<Integer> incrementLikes(@PathVariable("id") Long id) {
        Integer likes = postService.incrementLikes(id);
        return ResponseEntity.ok(likes);
    }

    @PutMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> updateImage(@PathVariable("id") Long id,
                                            @RequestPart("image") MultipartFile image) throws Exception {
        byte[] bytes = image.getBytes();
        if (Objects.requireNonNull(bytes).length == 0) {
            return ResponseEntity.badRequest().build();
        }
        postService.updateImage(id, bytes);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/image")
    public ResponseEntity<byte[]> getImage(@PathVariable("id") Long id) {
        byte[] image = postService.getImage(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(image);
    }
}
