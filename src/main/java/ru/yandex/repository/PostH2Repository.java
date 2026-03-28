package ru.yandex.repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import ru.yandex.model.Post;

import java.io.IOException;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Repository
public class PostH2Repository implements PostRepository {

    private final ObjectMapper objectMapper;
    private final JdbcTemplate jdbcTemplate;

    public PostH2Repository(ObjectMapper objectMapper, JdbcTemplate jdbcTemplate) {
        this.objectMapper = objectMapper;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<Post> findById(Long id) {
        List<Post> posts = jdbcTemplate.query(
                """
                        SELECT id, title, text, likes_count, comments_count, tags
                        FROM posts
                        WHERE id = ?
                        """,
                (rs, rowNum) -> new Post(
                        rs.getLong("id"),
                        rs.getString("title"),
                        rs.getString("text"),
                        parseTags(rs.getString("tags")),
                        rs.getInt("likes_count"),
                        rs.getInt("comments_count")
                ),
                id
        );
        return posts.stream().findFirst();
    }

    @Override
    public List<Post> findAll(String search, int offset, int limit) {
        String normalized = search == null ? "" : search.trim().toLowerCase();
        String like = "%" + normalized + "%";

        return jdbcTemplate.query(
                """
                        SELECT id, title, text, likes_count, comments_count, tags
                        FROM posts
                        WHERE (? = '' OR LOWER(title) LIKE ? OR LOWER(text) LIKE ?)
                        ORDER BY id DESC
                        LIMIT ? OFFSET ?
                        """,
                (rs, rowNum) -> new Post(
                        rs.getLong("id"),
                        rs.getString("title"),
                        rs.getString("text"),
                        parseTags(rs.getString("tags")),
                        rs.getInt("likes_count"),
                        rs.getInt("comments_count")
                ),
                normalized,
                like,
                like,
                limit,
                offset
        );
    }

    @Override
    public long count(String search) {
        String normalized = search == null ? "" : search.trim().toLowerCase();
        String like = "%" + normalized + "%";
        Long total = jdbcTemplate.queryForObject(
                """
                        SELECT COUNT(*)
                        FROM posts
                        WHERE (? = '' OR LOWER(title) LIKE ? OR LOWER(text) LIKE ?)
                        """,
                Long.class,
                normalized,
                like,
                like
        );
        return total == null ? 0 : total;
    }

    @Override
    public Post create(String title, String text, List<String> tags) {
        String sql = "INSERT INTO posts (title, text, tags, likes_count, comments_count) VALUES (?, ?, ?, 0, 0)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        try {
            String tagsRawJson = objectMapper.writeValueAsString(tags == null ? Collections.emptyList() : tags);
            jdbcTemplate.update(con -> {
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, title);
                ps.setString(2, text);
                ps.setString(3, tagsRawJson);
                return ps;
            }, keyHolder);

            Number key = keyHolder.getKey();
            long id = key == null ? -1 : key.longValue();
            return new Post(id, title, text, tags == null ? Collections.emptyList() : tags, 0, 0);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Post> update(Post post) {
        int updated;
        try {
            updated = jdbcTemplate.update(
                    """
                            UPDATE posts
                            SET title = ?, text = ?, tags = ?
                            WHERE id = ?
                            """,
                    post.getTitle(),
                    post.getText(),
                    objectMapper.writeValueAsString(post.getTags() == null ? Collections.emptyList() : post.getTags()),
                    post.getId()
            );
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        if (updated == 0) {
            return Optional.empty();
        }
        return findById(post.getId());
    }

    @Override
    public boolean deleteById(Long id) {
        return jdbcTemplate.update("DELETE FROM posts WHERE id = ?", id) > 0;
    }

    @Override
    public Optional<Integer> incrementLikes(Long id) {
        int updated = jdbcTemplate.update(
                "UPDATE posts SET likes_count = likes_count + 1 WHERE id = ?",
                id
        );
        if (updated == 0) {
            return Optional.empty();
        }
        Integer likes = jdbcTemplate.queryForObject(
                "SELECT likes_count FROM posts WHERE id = ?",
                Integer.class,
                id
        );
        return Optional.ofNullable(likes);
    }

    @Override
    public boolean updateImage(Long id, byte[] bytes) {
        return jdbcTemplate.update("UPDATE posts SET image = ? WHERE id = ?", bytes, id) > 0;
    }

    @Override
    public Optional<byte[]> findImage(Long id) {
        List<byte[]> images = jdbcTemplate.query(
                "SELECT image FROM posts WHERE id = ?",
                (rs, rowNum) -> rs.getBytes("image"),
                id
        );
        return images.stream().findFirst();
    }

    @Override
    public void incrementCommentsCount(Long postId) {
        jdbcTemplate.update(
                "UPDATE posts SET comments_count = comments_count + 1 WHERE id = ?",
                postId
        );
    }

    @Override
    public void decrementCommentsCount(Long postId) {
        jdbcTemplate.update(
                """
                        UPDATE posts
                        SET comments_count = CASE WHEN comments_count > 0 THEN comments_count - 1 ELSE 0 END
                        WHERE id = ?
                        """,
                postId
        );
    }

    private List<String> parseTags(String tagsRawJson) {
        if (tagsRawJson == null || tagsRawJson.isBlank()) {
            return Collections.emptyList();
        }
        try {
            return objectMapper.readValue(tagsRawJson, new TypeReference<>() {
            });
        } catch (IOException e) {
            throw new RuntimeException("Failed to parse tags json", e);
        }
    }
}
