package ru.yandex.web.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BlogApiMvcIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("DELETE FROM comments");
        jdbcTemplate.update("DELETE FROM posts");
    }

    @Test
    void fullPostFlowWorks() throws Exception {
        String createBody = objectMapper.writeValueAsString(
                Map.of("title", "Test title", "text", "X".repeat(200), "tags", List.of("java", "mvc"))
        );

        String createdJson = mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.likesCount").value(0))
                .andReturn()
                .getResponse()
                .getContentAsString();

        long id = objectMapper.readTree(createdJson).get("id").asLong();

        mockMvc.perform(get("/api/posts")
                        .param("search", "test")
                        .param("pageNumber", "1")
                        .param("pageSize", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.posts[0].text").value(org.hamcrest.Matchers.endsWith("...")));

        mockMvc.perform(post("/api/posts/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));

        String updateBody = objectMapper.writeValueAsString(
                Map.of("id", id, "title", "Updated", "text", "Updated text", "tags", List.of("tag"))
        );

        mockMvc.perform(put("/api/posts/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated"));

        mockMvc.perform(post("/api/posts/{id}/likes", id))
                .andExpect(status().isOk())
                .andExpect(content().string("1"));

        MockMultipartFile image = new MockMultipartFile(
                "image",
                "image.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                new byte[]{1, 2, 3, 4}
        );

        mockMvc.perform(multipart("/api/posts/{id}/image", id)
                        .file(image)
                        .with(request -> {
                            request.setMethod("PUT");
                            return request;
                        }))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/posts/{id}/image", id))
                .andExpect(status().isOk())
                .andExpect(content().bytes(new byte[]{1, 2, 3, 4}));
    }

    @Test
    void fullCommentFlowWorks() throws Exception {
        String createPost = objectMapper.writeValueAsString(
                Map.of("title", "Post", "text", "Body", "tags", List.of())
        );
        String postJson = mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPost))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        long postId = objectMapper.readTree(postJson).get("id").asLong();

        String createComment = objectMapper.writeValueAsString(
                Map.of("text", "First comment", "postId", postId)
        );
        String commentJson = mockMvc.perform(post("/api/posts/{postId}/comments", postId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createComment))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.postId").value(postId))
                .andReturn()
                .getResponse()
                .getContentAsString();
        long commentId = objectMapper.readTree(commentJson).get("id").asLong();

        mockMvc.perform(get("/api/posts/{postId}/comments", postId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(commentId));

        String updateComment = objectMapper.writeValueAsString(
                Map.of("id", commentId, "text", "Edited comment", "postId", postId)
        );
        mockMvc.perform(put("/api/posts/{postId}/comments/{commentId}", postId, commentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateComment))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value("Edited comment"));

        mockMvc.perform(delete("/api/posts/{postId}/comments/{commentId}", postId, commentId))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/posts/{id}", postId))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldReturnBadRequestWhenCommentPathPostIdDoesNotMatchBodyPostId() throws Exception {
        String createPost = objectMapper.writeValueAsString(
                Map.of("title", "Post", "text", "Body", "tags", List.of())
        );
        String postJson = mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPost))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        long postId = objectMapper.readTree(postJson).get("id").asLong();

        String createComment = objectMapper.writeValueAsString(
                Map.of("text", "First comment", "postId", postId)
        );

        mockMvc.perform(post("/api/posts/{postId}/comments", postId + 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createComment))
                .andExpect(status().isBadRequest());
    }
}
