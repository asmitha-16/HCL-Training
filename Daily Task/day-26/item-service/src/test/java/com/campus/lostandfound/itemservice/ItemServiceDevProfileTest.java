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
@ActiveProfiles("dev")
class ItemServiceDevProfileTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void devProfileExposesActuatorHealthAndDevProperties() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(get("/api/v1/items/config-info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.environmentLabel").value("DEV-SANDBOX"))
                .andExpect(jsonPath("$.defaultLockerPrefix").value("DEV-LOCKER-"))
                .andExpect(jsonPath("$.privacyMaskEnabled").value(false))
                .andExpect(jsonPath("$.expiryDays").value(60));
    }
}
