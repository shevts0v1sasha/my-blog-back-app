package ru.yandex.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import ru.yandex.config.DataSourceConfiguration;
import ru.yandex.config.RepositoryTestConfiguration;
import ru.yandex.model.Post;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringJUnitConfig(classes = {RepositoryTestConfiguration.class, DataSourceConfiguration.class})
class PostRepositoryIntegrationTest {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanDb() {
        jdbcTemplate.update("DELETE FROM comments");
        jdbcTemplate.update("DELETE FROM posts");
    }

    @Test
    void createAndFindByIdWorks() {
        Post created = postRepository.create("Title", "Body", List.of("java", "spring"));

        Post loaded = postRepository.findById(created.getId()).orElseThrow();

        assertEquals("Title", loaded.getTitle());
        assertEquals("Body", loaded.getText());
        assertEquals(List.of("java", "spring"), loaded.getTags());
        assertEquals(0, loaded.getLikesCount());
        assertEquals(0, loaded.getCommentsCount());
    }

    @Test
    void searchAndPaginationWork() {
        postRepository.create("Alpha post", "content", List.of());
        postRepository.create("Beta post", "another", List.of());
        postRepository.create("Gamma", "contains alpha", List.of());

        List<Post> page = postRepository.findAll("alpha", 0, 2);
        long total = postRepository.count("alpha");

        assertEquals(2, total);
        assertEquals(2, page.size());
    }

    @Test
    void updateDeleteAndLikesWork() {
        Post created = postRepository.create("Old", "Old text", List.of("x"));
        Post updated = postRepository.update(new Post(created.getId(), "New", "New text", List.of("y"), 0, 0))
                .orElseThrow();

        assertEquals("New", updated.getTitle());
        assertEquals(List.of("y"), updated.getTags());

        int likes = postRepository.incrementLikes(created.getId()).orElseThrow();
        assertEquals(1, likes);

        assertTrue(postRepository.deleteById(created.getId()));
        assertTrue(postRepository.findById(created.getId()).isEmpty());
    }
}
