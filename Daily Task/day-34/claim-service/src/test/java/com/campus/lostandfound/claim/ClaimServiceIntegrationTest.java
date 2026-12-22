package com.campus.lostandfound.claim;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
class ClaimServiceIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @Test
    void fullClaimApprovalHandoverFr6AndAnalyticsFlowWorks() throws Exception {
        // 1. Validation check: blank answer -> 400 ProblemDetail
        mockMvc.perform(post("/api/v1/found-items/FND-201/claims")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"claimantUserId":"USR-STU-01","verificationAnswer":""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.errors", hasSize(greaterThanOrEqualTo(1))));

        // 2. Submit two competing claims for FND-201
        String c1Body = mockMvc.perform(post("/api/v1/found-items/FND-201/claims")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"claimantUserId":"USR-STU-01","lostReportId":"LOST-101","verificationAnswer":"GitHub Octocat sticker and scratch on USB-C"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/claims/")))
                .andReturn().getResponse().getContentAsString();
        String claim1Id = objectMapper.readTree(c1Body).get("claimId").asText();

        String c2Body = mockMvc.perform(post("/api/v1/found-items/FND-201/claims")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"claimantUserId":"USR-STU-02","verificationAnswer":"Silver Apple laptop found near library"}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String claim2Id = objectMapper.readTree(c2Body).get("claimId").asText();

        // 3. Approve claim 1 -> auto-rejects claim 2 under FR6
        mockMvc.perform(patch("/api/v1/claims/" + claim1Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"APPROVED","officerId":"USR-SEC-01","reviewRemarks":"Sticker verified"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        // 4. Attempting to approve competing claim 2 returns 409 Conflict (FR6)
        mockMvc.perform(patch("/api/v1/claims/" + claim2Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"APPROVED","officerId":"USR-SEC-02","reviewRemarks":"Second attempt"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        // 5. Record handover (FR5)
        mockMvc.perform(post("/api/v1/handovers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"claimId":"%s","officerUserId":"USR-SEC-01","recipientGovIdNo":"STU-991100","lockerReleased":"LOCKER-E10"}
                                """.formatted(claim1Id)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.lockerReleased").value("LOCKER-E10"));

        // 6. Paginated list & Recovery rate analytics (FR8)
        mockMvc.perform(get("/api/v1/claims?page=0&size=20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(2))));

        String statsBody = mockMvc.perform(get("/api/v1/analytics/recovery-rate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalHandovers").value(1))
                .andReturn().getResponse().getContentAsString();
        JsonNode stats = objectMapper.readTree(statsBody);
        assert stats.get("recoveryRatePercentage").asDouble() > 0.0;
    }
}
