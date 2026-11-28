package com.portfolio.news.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class ArticleControllerTest {

    @Autowired
    MockMvc mvc;

    private static final String NEW_ARTICLE = """
            {"title":"Test Headline","summary":"A short summary","content":"Body text",
             "author":"Test Reporter","category":"TECH","status":"DRAFT","featured":false}
            """;

    @Test
    void listRequiresAuthentication() throws Exception {
        mvc.perform(get("/api/articles")).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "READER")
    void readerCanListArticles() throws Exception {
        mvc.perform(get("/api/articles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    @WithMockUser(roles = "READER")
    void readerCannotCreate() throws Exception {
        mvc.perform(post("/api/articles").contentType(MediaType.APPLICATION_JSON).content(NEW_ARTICLE))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "EDITOR")
    void editorCanCreate() throws Exception {
        mvc.perform(post("/api/articles").contentType(MediaType.APPLICATION_JSON).content(NEW_ARTICLE))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.slug").value("test-headline"))
                .andExpect(jsonPath("$.title").value("Test Headline"));
    }

    @Test
    @WithMockUser(roles = "EDITOR")
    void validationRejectsBlankTitle() throws Exception {
        String invalid = """
                {"title":"","author":"A","category":"TECH","status":"DRAFT"}
                """;
        mvc.perform(post("/api/articles").contentType(MediaType.APPLICATION_JSON).content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.title").exists());
    }

    @Test
    @WithMockUser(roles = "EDITOR")
    void editorCannotDelete() throws Exception {
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/articles/1"))
                .andExpect(status().isForbidden());
    }
}
