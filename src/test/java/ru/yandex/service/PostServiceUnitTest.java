package ru.yandex.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import ru.yandex.dto.PostListResponse;
import ru.yandex.dto.UpdatePostRequest;
import ru.yandex.model.Post;
import ru.yandex.repository.PostRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@ExtendWith(MockitoExtension.class)
class PostServiceUnitTest {

    @Mock
    private PostRepository postRepository;

    @InjectMocks
    private PostService postService;

    @Test
    void getReturnsPreviewAndPagingFields() {
        Post post = new Post(1L, "Title", "A".repeat(150), List.of("tag"), 1, 2);
        when(postRepository.count("q")).thenReturn(1L);
        when(postRepository.findAll("q", 0, 5)).thenReturn(List.of(post));

        PostListResponse response = postService.get("q", 1, 5);

        assertTrue(response.posts().getFirst().getText().endsWith("..."));
        assertEquals(1, response.lastPage());
        assertFalse(response.hasPrev());
        assertFalse(response.hasNext());
    }

    @Test
    void updatePreservesLikesAndCommentsCounters() {
        Post existing = new Post(1L, "Old", "Old text", List.of("tag"), 7, 3);
        when(postRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(postRepository.update(any(Post.class))).thenAnswer(invocation -> Optional.of(invocation.getArgument(0)));

        Post updated = postService.update(new UpdatePostRequest(1L, "New", "New text", List.of("new")));

        assertEquals("New", updated.getTitle());
        assertEquals("New text", updated.getText());
        assertEquals(List.of("new"), updated.getTags());
        assertEquals(7, updated.getLikesCount());
        assertEquals(3, updated.getCommentsCount());
    }

    @Test
    void updateThrowsNotFoundWhenPostDoesNotExist() {
        when(postRepository.findById(999L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> postService.update(new UpdatePostRequest(999L, "New", "Text", List.of()))
        );

        assertEquals(NOT_FOUND, exception.getStatusCode());
    }
}
