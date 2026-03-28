package ru.yandex.dto;

import ru.yandex.model.Post;

import java.util.List;

public record PostListResponse(List<Post> posts,
                               boolean hasPrev,
                               boolean hasNext,
                               Integer lastPage) {
}
