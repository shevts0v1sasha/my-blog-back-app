package ru.yandex.service;

import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import ru.yandex.dto.CreatePostRequest;
import ru.yandex.dto.PostListResponse;
import ru.yandex.dto.UpdatePostRequest;
import ru.yandex.model.Post;
import ru.yandex.repository.PostRepository;

import java.util.List;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class PostService {
    private static final int PREVIEW_TEXT_LIMIT = 128;

    private final PostRepository postRepository;

    public PostService(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    public PostListResponse get(String search,
                                Integer pageNumber,
                                Integer pageSize) {
        int normalizedPage = pageNumber == null ? 1 : pageNumber;
        int normalizedSize = pageSize == null ? 1 : pageSize;
        if (normalizedPage < 1 || normalizedSize < 1) {
            throw new ResponseStatusException(BAD_REQUEST, "pageNumber and pageSize must be greater than 0");
        }

        int offset = (normalizedPage - 1) * normalizedSize;
        long totalItems = postRepository.count(search);
        List<Post> list = postRepository.findAll(search, offset, normalizedSize)
                .stream()
                .map(this::toPreviewPost)
                .toList();

        int lastPage = Math.max(1, (int) Math.ceil(totalItems / (double) normalizedSize));
        boolean hasPrev = normalizedPage > 1;
        boolean hasNext = normalizedPage < lastPage;
        return new PostListResponse(list, hasPrev, hasNext, lastPage);
    }

    public Post findById(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Post not found"));
    }

    public Post create(CreatePostRequest request) {
        return postRepository.create(request.title(), request.text(), request.tags());
    }

    public Post update(Long pathId, UpdatePostRequest request) {
        if (!pathId.equals(request.id())) {
            throw new ResponseStatusException(BAD_REQUEST, "Path id must match request id");
        }

        Post input = new Post(
                request.id(),
                request.title(),
                request.text(),
                request.tags(),
                0,
                0
        );

        return postRepository.update(input)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Post not found"));
    }

    public void delete(Long id) {
        if (!postRepository.deleteById(id)) {
            throw new ResponseStatusException(NOT_FOUND, "Post not found");
        }
    }

    public int incrementLikes(Long id) {
        return postRepository.incrementLikes(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Post not found"));
    }

    public void updateImage(Long id, byte[] imageBytes) {
        if (!postRepository.updateImage(id, imageBytes)) {
            throw new ResponseStatusException(NOT_FOUND, "Post not found");
        }
    }

    public byte[] getImage(Long id) {
        byte[] image = postRepository.findImage(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Post not found"));
        if (image == null || image.length == 0) {
            throw new ResponseStatusException(NOT_FOUND, "Image not found");
        }
        return image;
    }

    private Post toPreviewPost(Post post) {
        String previewText = post.getText();
        if (previewText != null && previewText.length() > PREVIEW_TEXT_LIMIT) {
            previewText = previewText.substring(0, PREVIEW_TEXT_LIMIT) + "…";
        }
        return new Post(
                post.getId(),
                post.getTitle(),
                previewText,
                post.getTags(),
                post.getLikesCount(),
                post.getCommentsCount()
        );
    }
}
