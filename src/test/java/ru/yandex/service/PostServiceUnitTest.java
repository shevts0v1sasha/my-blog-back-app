package ru.yandex.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.yandex.dto.PostListResponse;
import ru.yandex.model.Post;
import ru.yandex.repository.PostRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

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

        assertTrue(response.posts().getFirst().getText().endsWith("…"));
        assertEquals(1, response.lastPage());
        assertFalse(response.hasPrev());
        assertFalse(response.hasNext());
    }
}
