package com.campus.lostandfound.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class CampusValidationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void invalidLostReportReturns400ProblemDetailNever500() throws Exception {
        String futureDate = LocalDate.now().plusDays(3).toString();
        mockMvc.perform(post("/api/v1/lost-reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reporterUserId": "",
                                  "reporterEmail": "student@gmail.com",
                                  "categoryCode": "ELECTRONICS",
                                  "locationCode": "LOC-LIB-01",
                                  "title": "AB",
                                  "description": "short",
                                  "lostDate": "%s",
                                  "estimatedValue": -50
                                }
                                """.formatted(futureDate)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors", hasSize(greaterThanOrEqualTo(5))))
                .andExpect(jsonPath("$.errors[*].field", hasItem("reporterEmail")));
    }

    @Test
    void invalidCustodyLockerReturns400ProblemDetail() throws Exception {
        mockMvc.perform(post("/api/v1/found-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "finderUserId": "USR-SEC-01",
                                  "categoryCode": "ELECTRONICS",
                                  "locationCode": "LOC-LIB-01",
                                  "title": "Black Dell Laptop",
                                  "description": "Found on second floor reading table near window",
                                  "foundDate": "%s",
                                  "custodyLockerId": "BAD_LOCKER",
                                  "secretVerificationHint": "Ubuntu sticker on lid"
                                }
                                """.formatted(LocalDate.now())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field", hasItem("custodyLockerId")));
    }

    @Test
    void validFoundItemAndNotFoundReturnExpectedStatuses() throws Exception {
        mockMvc.perform(post("/api/v1/found-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "finderUserId": "USR-SEC-01",
                                  "categoryCode": "ELECTRONICS",
                                  "locationCode": "LOC-LIB-01",
                                  "title": "Black Dell Laptop",
                                  "description": "Found on second floor reading table near window",
                                  "foundDate": "%s",
                                  "custodyLockerId": "LOCKER-E10",
                                  "secretVerificationHint": "Ubuntu sticker on lid"
                                }
                                """.formatted(LocalDate.now())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.custodyLockerId").value("LOCKER-E10"));

        mockMvc.perform(get("/api/v1/lost-reports/LOST-MISSING"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404));
    }
}
