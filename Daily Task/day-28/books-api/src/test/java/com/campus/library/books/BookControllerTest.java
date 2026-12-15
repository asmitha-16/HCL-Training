package com.campus.library.books;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void crudLifecycleVerifiesStatusCodesAndLocationHeader() throws Exception {
        // 1. Search by query param
        mockMvc.perform(get("/api/v1/books").param("author", "Bloch"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value("BK-101"));

        // 2. POST -> 201 Created + Location header
        MvcResult postResult = mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "isbn": "978-1617294945",
                                  "title": "Spring in Action",
                                  "author": "Craig Walls",
                                  "category": "SPRING",
                                  "totalCopies": 3
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/books/BK-")))
                .andExpect(jsonPath("$.availableCopies").value(3))
                .andReturn();

        String location = postResult.getResponse().getHeader("Location");
        String createdId = location.substring(location.lastIndexOf('/') + 1);

        // 3. GET created resource
        mockMvc.perform(get("/api/v1/books/{id}", createdId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Spring in Action"));

        // 4. PATCH partial update -> 200 OK
        mockMvc.perform(patch("/api/v1/books/{id}", createdId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"availableCopies\": 2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.availableCopies").value(2));

        // 5. DELETE -> 204 No Content, followed by 404 Not Found
        mockMvc.perform(delete("/api/v1/books/{id}", createdId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/books/{id}", createdId))
                .andExpect(status().isNotFound());
    }
}
