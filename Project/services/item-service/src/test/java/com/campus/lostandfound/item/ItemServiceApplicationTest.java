package com.campus.lostandfound.item;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ItemServiceApplicationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void intakeMatchingMaskingValidationAndOpenApiWork() throws Exception {
        // Reference lookup endpoints
        mockMvc.perform(get("/api/v1/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
        mockMvc.perform(get("/api/v1/locations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));

        // NFR-P1 masking for student vs unmasked for security desk (JSON & XML)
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

        // NFR-04 pagination cap: requesting size=500 must cap at 100
        mockMvc.perform(get("/api/v1/lost-reports?page=0&size=500"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(100));

        // Full FR1 CRUD lifecycle: POST (201 + Location) -> GET -> PATCH -> DELETE (204) -> GET (404)
        MvcResult created = mockMvc.perform(post("/api/v1/lost-reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"reporterUserId":"USR-STU-99","categoryCode":"ELECTRONICS","locationCode":"LOC-LIB-01","title":"Sony WH-1000XM5 Headphones","description":"Black noise cancelling headphones in hard carry case","lostDate":"2026-12-12","estimatedValue":350.00}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.status").value("REPORTED"))
                .andReturn();
        String newId = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(patch("/api/v1/lost-reports/" + newId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"MATCHED"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("MATCHED"));

        mockMvc.perform(delete("/api/v1/lost-reports/" + newId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/lost-reports/" + newId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"));

        // FR2 PATCH found item locker & validation guard
        mockMvc.perform(patch("/api/v1/found-items/FND-201")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"custodyLockerId":"LOCKER-E99"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.custodyLockerId").value("LOCKER-E99"));

        // NFR-13 validation ProblemDetail on POST & PATCH & malformed JSON
        mockMvc.perform(post("/api/v1/found-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"finderUserId":"USR-SEC-01","categoryCode":"ELECTRONICS","locationCode":"LOC-LIB-01","title":"X","description":"short","foundDate":"2026-12-14","custodyLockerId":"BAD","secretVerificationHint":"ok"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.errors", hasSize(greaterThanOrEqualTo(3))));

        mockMvc.perform(patch("/api/v1/lost-reports/LOST-101")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"NOT_A_VALID_STATUS"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.errors[0].field").value("status"));

        mockMvc.perform(post("/api/v1/lost-reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{broken-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Malformed Request Body"));

        // FR7 expiry batch endpoint
        mockMvc.perform(post("/api/v1/expiry-batches?asOfDate=2027-06-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", isA(java.util.List.class)));

        // NFR-11 Actuator + NFR-14 OpenAPI spec verification & export to target/
        mockMvc.perform(get("/actuator/health")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UP"));

        MvcResult docs = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/lost-reports/{id}/matches']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/found-items/{id}'].patch").exists())
                .andExpect(jsonPath("$.paths['/api/v1/lost-reports/{id}'].delete").exists())
                .andExpect(jsonPath("$.paths['/api/v1/categories']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/locations']").exists())
                .andReturn();

        JsonNode tree = objectMapper.readTree(docs.getResponse().getContentAsString(StandardCharsets.UTF_8));
        Files.createDirectories(Path.of("target"));
        Files.writeString(Path.of("target/item-service-openapi.json"),
                objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(tree), StandardCharsets.UTF_8);
    }
}
