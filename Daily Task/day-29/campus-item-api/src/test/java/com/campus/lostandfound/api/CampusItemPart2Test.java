package com.campus.lostandfound.api;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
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
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class CampusItemPart2Test {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @Order(1)
    void contentNegotiationJsonAndXmlWorksForFoundItem() throws Exception {
        mockMvc.perform(get("/api/v1/found-items/FND-201").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(header().string("X-API-Version", "1"))
                .andExpect(jsonPath("$.photoMasked").value(true))
                .andExpect(jsonPath("$.photoUrl", containsString("/masked/")));

        mockMvc.perform(get("/api/v1/found-items/FND-201")
                        .accept(MediaType.APPLICATION_XML)
                        .header("X-Campus-Role", "SECURITY_DESK"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(xpath("/FoundItemResponse/photoMasked").string("false"))
                .andExpect(xpath("/FoundItemResponse/custodyLockerId").string("LOCKER-E10"));
    }

    @Test
    @Order(2)
    void partialPatchUpdatesFoundItemLockerWithoutWipingDescription() throws Exception {
        mockMvc.perform(patch("/api/v1/found-items/FND-201")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("""
                                {"custodyLockerId":"LOCKER-E15"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.custodyLockerId").value("LOCKER-E15"))
                .andExpect(jsonPath("$.title").value("Apple MacBook Air 13\""));
    }

    @Test
    @Order(3)
    void nestedResourcesWorkForMatchesCategoriesLocationsAndClaims() throws Exception {
        mockMvc.perform(get("/api/v1/lost-reports/LOST-101/matches").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.matches", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.matches[0].foundItemId").value("FND-201"));

        mockMvc.perform(get("/api/v1/categories/ELECTRONICS/found-items").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].categoryCode").value("ELECTRONICS"));

        mockMvc.perform(get("/api/v1/locations/LOC-LIB-01/lost-reports").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].locationCode").value("LOC-LIB-01"));

        mockMvc.perform(post("/api/v1/found-items/FND-201/claims")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("""
                                {"claimantUserId":"USR-STU-01","lostReportId":"LOST-101","verificationAnswer":"GitHub Octocat sticker and scratch on right USB-C"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/claims/")))
                .andExpect(jsonPath("$.status").value("PENDING_VERIFICATION"));
    }
}
