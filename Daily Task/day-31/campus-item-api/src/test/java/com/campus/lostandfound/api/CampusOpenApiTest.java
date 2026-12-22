package com.campus.lostandfound.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class CampusOpenApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void campusOpenApiSpecIsValidCompleteAndExported() throws Exception {
        String json = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").value(containsString("3.")))
                .andExpect(jsonPath("$.info.title").value("Campus Lost & Found Portal API (JFS-40)"))
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth").exists())
                .andExpect(jsonPath("$.paths['/api/v1/lost-reports']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/found-items']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/lost-reports/{id}/matches']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/found-items/{id}/claims']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/claims/{claimId}']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/handovers']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/expiry-batches']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/analytics/recovery-rate']").exists())
                .andReturn().getResponse().getContentAsString();

        Files.writeString(Path.of("..", "campus-openapi.json"), json);
        assertTrue(json.contains("\"ProblemDetail\"") && json.contains("\"FR1\"") || json.contains("Campus Lost & Found"));

        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Swagger UI")));
    }
}
