package ru.yandex.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Post {

    @NotNull
    private Long id;
    @NotBlank
    private String title;
    @NotBlank
    private String text;

    private List<String> tags = new ArrayList<>();
    @PositiveOrZero
    private Integer likesCount;
    @PositiveOrZero
    private Integer commentsCount;

    public void addTag(String tag) {
        if (tags == null) {
            tags = new ArrayList<>();
        }

        tags.add(tag);
    }
}
