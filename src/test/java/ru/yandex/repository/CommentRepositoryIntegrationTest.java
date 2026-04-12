package ru.yandex.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import ru.yandex.config.DataSourceConfiguration;
import ru.yandex.config.RepositoryTestConfiguration;
import ru.yandex.dto.CommentResponse;
import ru.yandex.model.Post;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringJUnitConfig(classes = {RepositoryTestConfiguration.class, DataSourceConfiguration.class})
class CommentRepositoryIntegrationTest {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanDb() {
        jdbcTemplate.update("DELETE FROM comments");
        jdbcTemplate.update("DELETE FROM posts");
    }

    @Test
    void crudForCommentsWorks() {
        Post post = postRepository.create("Title", "Body", List.of());

        CommentResponse created = commentRepository.create(post.getId(), "first");
        assertNotNull(created.id());

        List<CommentResponse> comments = commentRepository.findByPostId(post.getId());
        assertEquals(1, comments.size());
        assertEquals("first", comments.getFirst().text());

        CommentResponse updated = commentRepository.update(post.getId(), created.id(), "edited").orElseThrow();
        assertEquals("edited", updated.text());

        assertTrue(commentRepository.delete(post.getId(), created.id()));
        assertTrue(commentRepository.findByPostId(post.getId()).isEmpty());
    }
}
