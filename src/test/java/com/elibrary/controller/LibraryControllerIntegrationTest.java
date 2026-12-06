package com.elibrary.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional // 每个测试方法执行后自动回滚数据库，保证测试用例之间互不干扰
class LibraryControllerIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(this.context).build();
    }

    @Test
    @DisplayName("GET /api/v1/publications - Should return seeded books and journals")
    void browsePublications_ReturnsSeededData() throws Exception {
        mockMvc.perform(get("/api/v1/publications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(3))));
    }

    @Test
    @DisplayName("GET /api/v1/publications?type=JOURNAL - Should filter by publication type")
    void browsePublications_FilterByType() throws Exception {
        mockMvc.perform(get("/api/v1/publications").param("type", "JOURNAL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].type", everyItem(is("JOURNAL"))));
    }

    @Test
    @DisplayName("Full Borrow -> View Borrows -> Return flow via HTTP endpoints")
    void fullBorrowAndReturnLifecycle() throws Exception {
        String userId = "integration-test-user";
        Long publicationId = 1L;

        // 1. 借阅图书 -> 返回 201 Created
        mockMvc.perform(post("/api/v1/publications/{id}/borrow", publicationId)
                        .header("X-User-Id", userId))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("BORROWED"))
                .andExpect(jsonPath("$.publicationId").value(publicationId));

        // 2. 重复借阅同一本书 -> 返回 409 Conflict
        mockMvc.perform(post("/api/v1/publications/{id}/borrow", publicationId)
                        .header("X-User-Id", userId))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("already has an active borrow")));

        // 3. 查看当前借阅列表 -> 包含刚借的书
        mockMvc.perform(get("/api/v1/users/me/borrows")
                        .header("X-User-Id", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].publicationId").value(publicationId));

        // 4. 归还图书 -> 返回 200 OK 且状态变为 RETURNED
        mockMvc.perform(post("/api/v1/publications/{id}/return", publicationId)
                        .header("X-User-Id", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RETURNED"));

        // 5. 再次查看当前借阅列表 -> 变为空列表
        mockMvc.perform(get("/api/v1/users/me/borrows")
                        .header("X-User-Id", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("GET /api/v1/publications/9999 - Should return 404 Not Found")
    void getPublicationDetails_NonExistentId_Returns404() throws Exception {
        mockMvc.perform(get("/api/v1/publications/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("POST /api/v1/publications/1/borrow without X-User-Id header - Should return 400 Bad Request")
    void borrowPublication_MissingHeader_Returns400() throws Exception {
        mockMvc.perform(post("/api/v1/publications/1/borrow"))
                .andExpect(status().isBadRequest());
    }
}
