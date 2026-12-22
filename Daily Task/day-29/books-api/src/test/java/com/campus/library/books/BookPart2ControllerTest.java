package com.campus.library.books;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class BookPart2ControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void contentNegotiationSupportsJsonAndXml() throws Exception {
        mockMvc.perform(get("/api/v1/books/BK-101").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.title").value("Effective Java"));

        mockMvc.perform(get("/api/v1/books/BK-101").accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(xpath("/BookResponse/title").string("Effective Java"));
    }

    @Test
    void patchUpdatesOnlySuppliedFields() throws Exception {
        mockMvc.perform(patch("/api/v1/books/BK-102")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("""
                                {"availableCopies": 1}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Spring in Action"))
                .andExpect(jsonPath("$.category").value("SPRING"))
                .andExpect(jsonPath("$.availableCopies").value(1));
    }

    @Test
    void nestedAuthorBooksEndpointWorks() throws Exception {
        mockMvc.perform(get("/api/v1/authors/AUTH-1/books").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(2))))
                .andExpect(jsonPath("$[0].authorId").value("AUTH-1"));

        mockMvc.perform(post("/api/v1/authors/AUTH-2/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("""
                                {"isbn":"978-1617294945","title":"Spring Boot in Action","category":"SPRING","totalCopies":4}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/books/")))
                .andExpect(jsonPath("$.author").value("Craig Walls"));
    }
}
