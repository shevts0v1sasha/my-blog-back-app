package ru.yandex.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import ru.yandex.dto.CommentResponse;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class CommentH2Repository implements CommentRepository {
    private final JdbcTemplate jdbcTemplate;

    public CommentH2Repository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<CommentResponse> findByPostId(Long postId) {
        return jdbcTemplate.query(
                """
                        SELECT id, text, post_id
                        FROM comments
                        WHERE post_id = ?
                        ORDER BY id ASC
                        """,
                (rs, rowNum) -> new CommentResponse(
                        rs.getLong("id"),
                        rs.getString("text"),
                        rs.getLong("post_id")
                ),
                postId
        );
    }

    @Override
    public Optional<CommentResponse> findById(Long postId, Long commentId) {
        List<CommentResponse> comments = jdbcTemplate.query(
                """
                        SELECT id, text, post_id
                        FROM comments
                        WHERE post_id = ? AND id = ?
                        """,
                (rs, rowNum) -> new CommentResponse(
                        rs.getLong("id"),
                        rs.getString("text"),
                        rs.getLong("post_id")
                ),
                postId,
                commentId
        );
        return comments.stream().findFirst();
    }

    @Override
    public CommentResponse create(Long postId, String text) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO comments (text, post_id) VALUES (?, ?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            ps.setString(1, text);
            ps.setLong(2, postId);
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        long id = key == null ? -1 : key.longValue();
        return new CommentResponse(id, text, postId);
    }

    @Override
    public Optional<CommentResponse> update(Long postId, Long commentId, String text) {
        int updated = jdbcTemplate.update(
                "UPDATE comments SET text = ? WHERE id = ? AND post_id = ?",
                text,
                commentId,
                postId
        );
        if (updated == 0) {
            return Optional.empty();
        }
        return findById(postId, commentId);
    }

    @Override
    public boolean delete(Long postId, Long commentId) {
        return jdbcTemplate.update(
                "DELETE FROM comments WHERE id = ? AND post_id = ?",
                commentId,
                postId
        ) > 0;
    }
}
