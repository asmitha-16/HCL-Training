package com.campus.library.books;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class BookValidationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void invalidIsbnAndBlankFieldsReturn400ProblemDetailWithFieldErrors() throws Exception {
        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"isbn":"BAD-ISBN","title":"","author":"A","category":"","totalCopies":0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors", hasSize(greaterThanOrEqualTo(4))))
                .andExpect(jsonPath("$.errors[*].field", hasItem("isbn")));
    }

    @Test
    void malformedJsonReturns400Never500() throws Exception {
        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid-json"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void validBookWithValidIsbn13Returns201() throws Exception {
        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"isbn":"978-0134685991","title":"Effective Java 3rd Ed","author":"Joshua Bloch","category":"JAVA","totalCopies":5,"publisherContactEmail":"library@campus.edu"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Effective Java 3rd Ed"));
    }
}
