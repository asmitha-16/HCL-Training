package com.campus.lostandfound.api;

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
class CampusItemControllersTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void lostReportsCrudAndStatusCodesWorkCorrectly() throws Exception {
        // Filter by category query param
        mockMvc.perform(get("/api/v1/lost-reports").param("category", "ELECTRONICS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("LOST-1001"));

        // POST -> 201 Created + Location header
        MvcResult created = mockMvc.perform(post("/api/v1/lost-reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reporterUserId": "USR-011",
                                  "categoryCode": "ELECTRONICS",
                                  "locationCode": "LOC-CAF-01",
                                  "title": "Samsung Galaxy Buds2 Pro",
                                  "description": "Left on cafeteria counter",
                                  "lostDate": "2026-12-03",
                                  "brand": "Samsung",
                                  "color": "Purple",
                                  "estimatedValue": 170.00
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/lost-reports/LOST-")))
                .andExpect(jsonPath("$.status").value("REPORTED"))
                .andReturn();

        String loc = created.getResponse().getHeader("Location");
        String lostId = loc.substring(loc.lastIndexOf('/') + 1);

        // PATCH status -> 200 OK
        mockMvc.perform(patch("/api/v1/lost-reports/{id}", lostId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"MATCHED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("MATCHED"));

        // Invalid status -> 422 Unprocessable Entity
        mockMvc.perform(patch("/api/v1/lost-reports/{id}", lostId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"UNKNOWN_STATE\"}"))
                .andExpect(status().isUnprocessableEntity());

        // DELETE -> 204 No Content, then 404 Not Found
        mockMvc.perform(delete("/api/v1/lost-reports/{id}", lostId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/lost-reports/{id}", lostId))
                .andExpect(status().isNotFound());
    }

    @Test
    void foundItemsEnforcePrivacyMaskingAndCrudVerbs() throws Exception {
        // Student receives masked photo (NFR-P1)
        mockMvc.perform(get("/api/v1/found-items/FOUND-2028"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.photoMasked").value(true))
                .andExpect(jsonPath("$.photoUrl").value("/photos/masked/2028.png"));

        // Security desk receives unmasked photo (NFR-P1)
        mockMvc.perform(get("/api/v1/found-items/FOUND-2028")
                        .header("X-Campus-Role", "SECURITY_DESK"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.photoMasked").value(false))
                .andExpect(jsonPath("$.photoUrl").value("/photos/original/2028.png"));

        // POST -> 201 + Location with 60-day expiry calculation (FR7)
        MvcResult created = mockMvc.perform(post("/api/v1/found-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "finderUserId": "USR-004",
                                  "categoryCode": "KEYS",
                                  "locationCode": "LOC-ENG-01",
                                  "title": "Silver Yamaha Scooter Key",
                                  "description": "Found on engineering quad path",
                                  "foundDate": "2026-12-03",
                                  "custodyLockerId": "LOCKER-SEC-C07",
                                  "secretVerificationHint": "Black leather fob stamped Y"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/found-items/FOUND-")))
                .andExpect(jsonPath("$.expiryDate").value("2027-02-01"))
                .andExpect(jsonPath("$.status").value("IN_CUSTODY"))
                .andReturn();

        String loc = created.getResponse().getHeader("Location");
        String foundId = loc.substring(loc.lastIndexOf('/') + 1);

        // Conflict when deleting CLAIM_PENDING item -> 409 Conflict
        mockMvc.perform(delete("/api/v1/found-items/FOUND-2024"))
                .andExpect(status().isConflict());

        // Delete IN_CUSTODY item -> 204 No Content
        mockMvc.perform(delete("/api/v1/found-items/{id}", foundId))
                .andExpect(status().isNoContent());
    }
}
