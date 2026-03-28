package ru.yandex.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.yandex.dto.CommentResponse;
import ru.yandex.dto.CreateCommentRequest;
import ru.yandex.model.Post;
import ru.yandex.repository.CommentRepository;
import ru.yandex.repository.PostRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommentsServiceUnitTest {

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private PostRepository postRepository;

    @InjectMocks
    private CommentsService commentsService;

    @Test
    void createCommentIncrementsPostCommentsCounter() {
        when(postRepository.findById(1L)).thenReturn(Optional.of(
                new Post(1L, "t", "x", java.util.List.of(), 0, 0)
        ));
        when(commentRepository.create(1L, "hello"))
                .thenReturn(new CommentResponse(5L, "hello", 1L));

        CommentResponse response = commentsService.create(1L, new CreateCommentRequest("hello", 1L));

        assertEquals(5L, response.id());
        verify(postRepository, times(1)).incrementCommentsCount(1L);
    }
}
