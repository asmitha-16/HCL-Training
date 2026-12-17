package com.campus.lostandfound.item;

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
class ItemServiceApplicationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void intakeMatchingMaskingValidationAndOpenApiWork() throws Exception {
        // NFR-P1 masking for student vs unmasked for security desk
        mockMvc.perform(get("/api/v1/found-items/FND-201").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.photoMasked").value(true));

        mockMvc.perform(get("/api/v1/found-items/FND-201")
                        .accept(MediaType.APPLICATION_XML)
                        .header("X-Campus-Role", "SECURITY_DESK"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(xpath("/FoundItemResponse/photoMasked").string("false"));

        // FR3 + NFR-P2 matching < 1000 ms
        mockMvc.perform(get("/api/v1/lost-reports/LOST-101/matches"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.executionTimeMs", lessThan(1000)))
                .andExpect(jsonPath("$.matches[0].foundItemId").value("FND-201"));

        // NFR-13 validation ProblemDetail
        mockMvc.perform(post("/api/v1/found-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"finderUserId":"USR-SEC-01","categoryCode":"ELECTRONICS","locationCode":"LOC-LIB-01","title":"X","description":"short","foundDate":"2026-12-14","custodyLockerId":"BAD","secretVerificationHint":"ok"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.errors", hasSize(greaterThanOrEqualTo(3))));

        // NFR-11 & NFR-14 Actuator + OpenAPI
        mockMvc.perform(get("/actuator/health")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UP"));
        mockMvc.perform(get("/v3/api-docs")).andExpect(status().isOk()).andExpect(jsonPath("$.paths['/api/v1/lost-reports/{id}/matches']").exists());
    }
}
