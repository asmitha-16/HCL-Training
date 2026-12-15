package com.campus.lostandfound.itemservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("prod")
class ItemServiceProdProfileTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void prodProfileEnforcesPrivacyMaskingAndProdLockerPrefix() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(get("/api/v1/items/config-info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.environmentLabel").value("PRODUCTION-CAMPUS"))
                .andExpect(jsonPath("$.defaultLockerPrefix").value("LOCKER-SEC-"))
                .andExpect(jsonPath("$.privacyMaskEnabled").value(true))
                .andExpect(jsonPath("$.maxCatalogPageSize").value(50));
    }
}
