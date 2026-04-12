package ru.yandex.repository;

import ru.yandex.model.Post;

import java.util.List;
import java.util.Optional;

public interface PostRepository {

    Optional<Post> findById(Long id);

    List<Post> findAll(String search, int offset, int limit);

    long count(String search);

    Post create(String title, String text, List<String> tags);

    Optional<Post> update(Post post);

    boolean deleteById(Long id);

    Optional<Integer> incrementLikes(Long id);

    boolean updateImage(Long id, byte[] bytes);

    Optional<byte[]> findImage(Long id);

    void incrementCommentsCount(Long postId);

    void decrementCommentsCount(Long postId);
}
