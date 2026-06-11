package com.masterclass.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

class AppIntegrationTest extends IntegrationTestBase {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @Test
    void lessonCrudFlow() throws Exception {
        String token = login("admin@example.com", "admin123");

        String body = """
                {"categoryCode":"KNITTING","title":"Test","productName":"шапка","rutubeVideoId":"abc123"}
                """;
        String created = mockMvc.perform(post("/api/lessons")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        long id = objectMapper.readTree(created).get("id").asLong();

        mockMvc.perform(get("/api/lessons/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productName").value("шапка"));

        mockMvc.perform(put("/api/lessons/" + id)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""{"title":"Updated"}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated"));

        mockMvc.perform(delete("/api/lessons/" + id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/lessons/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void createLessonWithoutAuthReturns401or403() throws Exception {
        mockMvc.perform(post("/api/lessons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"categoryCode":"KNITTING","title":"T","productName":"p","rutubeVideoId":"v"}
                                """))
                .andExpect(result -> {
                    int status = result.getResponse().getStatus();
                    assert status == 401 || status == 403;
                });
    }

    @Test
    void createLessonAsUserReturns403() throws Exception {
        String token = login("demo@example.com", "demo123");
        mockMvc.perform(post("/api/lessons")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"categoryCode":"KNITTING","title":"T","productName":"p","rutubeVideoId":"v"}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void createLessonWithBlankTitleReturns400() throws Exception {
        String token = login("admin@example.com", "admin123");
        mockMvc.perform(post("/api/lessons")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"categoryCode":"KNITTING","title":"","productName":"шапка","rutubeVideoId":"abc"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void getLessonNotFoundReturns404() throws Exception {
        mockMvc.perform(get("/api/lessons/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void searchWithEmptyQueryReturns400() throws Exception {
        mockMvc.perform(get("/api/lessons/search").param("product", "  "))
                .andExpect(status().isBadRequest());
    }

    @Test
    void searchReturnsPagedResults() throws Exception {
        String token = login("admin@example.com", "admin123");
        mockMvc.perform(post("/api/lessons")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"categoryCode":"ORIGAMI","title":"Журавлик","productName":"оригами журавлик","rutubeVideoId":"orig1"}
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/lessons/search").param("product", "журавлик"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].productName").exists());
    }

    @Test
    void homeReturnsCategoriesOnly() throws Exception {
        mockMvc.perform(get("/api/home"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categories.length()").value(3));
    }

    @Test
    void categoriesListReturnsAll() throws Exception {
        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    void categoryLessonsReturnsPaginatedResponse() throws Exception {
        mockMvc.perform(get("/api/categories/KNITTING/lessons")
                        .param("page", "0")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(5));
    }

    @Test
    void favoritesRequireAuth() throws Exception {
        mockMvc.perform(get("/api/favorites"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void addFavoriteRequiresAuth() throws Exception {
        mockMvc.perform(post("/api/favorites")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""{"lessonId":1}"""))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deleteFavoriteRequiresAuth() throws Exception {
        mockMvc.perform(delete("/api/favorites/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void favoriteCrudFlow() throws Exception {
        String token = login("demo@example.com", "demo123");

        mockMvc.perform(post("/api/favorites")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""{"lessonId":1}"""))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/favorites")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].lesson.id").value(1));

        mockMvc.perform(post("/api/favorites")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""{"lessonId":1}"""))
                .andExpect(status().isBadRequest());

        mockMvc.perform(delete("/api/favorites/1")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/favorites")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void addFavoriteForNonExistentLessonReturns400or404() throws Exception {
        String token = login("demo@example.com", "demo123");
        mockMvc.perform(post("/api/favorites")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""{"lessonId":999999}"""))
                .andExpect(result -> {
                    int status = result.getResponse().getStatus();
                    assert status == 400 || status == 404;
                });
    }

    private String login(String email, String password) throws Exception {
        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("""
                                {"email":"%s","password":"%s"}
                                """, email, password)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).get("token").asText();
    }
}
