package com.hcl.assignment7.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hcl.assignment7.security.config.JwtProperties;
import com.hcl.assignment7.security.jwt.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtProperties jwtProperties;

    @Test
    void publicHealthEndpointIsAccessibleWithoutTokenAndSetsSecurityHeaders() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/public/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.access").value("PUBLIC"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("X-Frame-Options", "DENY"))
                .andExpect(header().string("Content-Security-Policy", "default-src 'none'; frame-ancestors 'none'"))
                .andReturn();

        logEvidence("GET /api/public/health (no token)", result);
    }

    @Test
    void loginRejectsInvalidCredentialsAndBlankPayload() throws Exception {
        MvcResult badCreds = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"student.test\",\"password\":\"WrongPassword!\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Unauthorized"))
                .andReturn();
        logEvidence("POST /api/auth/login (invalid password)", badCreds);

        MvcResult blankBody = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"\",\"password\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andReturn();
        logEvidence("POST /api/auth/login (blank payload)", blankBody);
    }

    @Test
    void protectedEndpointsRejectMissingTamperedAndExpiredTokens() throws Exception {
        MvcResult missing = mockMvc.perform(get("/api/protected/profile"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andReturn();
        logEvidence("GET /api/protected/profile (missing token)", missing);

        String validStudentToken = loginAndGetToken("student.test", "StudentTest#2026");
        String tamperedToken = validStudentToken.substring(0, validStudentToken.length() - 2) + "XX";

        MvcResult tampered = mockMvc.perform(get("/api/protected/profile")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tamperedToken))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid JWT signature"))
                .andReturn();
        logEvidence("GET /api/protected/profile (tampered signature)", tampered);

        Clock pastClock = Clock.fixed(Instant.now().minusSeconds(jwtProperties.expirationSeconds() + 120), ZoneOffset.UTC);
        JwtService pastJwtService = new JwtService(jwtProperties, objectMapper, pastClock);
        String expiredToken = pastJwtService.generateToken("student.test", List.of("ROLE_STUDENT")).token();

        MvcResult expired = mockMvc.perform(get("/api/protected/profile")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + expiredToken))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("JWT has expired"))
                .andReturn();
        logEvidence("GET /api/protected/profile (expired JWT)", expired);

        MvcResult unmapped = mockMvc.perform(get("/api/unmapped/route"))
                .andExpect(status().isUnauthorized())
                .andReturn();
        logEvidence("GET /api/unmapped/route (fail-closed check)", unmapped);
    }

    @Test
    void studentRoleCanAccessProfileAndDashboardButIsForbiddenFromAdminEndpoints() throws Exception {
        String studentToken = loginAndGetToken("student.test", "StudentTest#2026");

        MvcResult profile = mockMvc.perform(get("/api/protected/profile")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("student.test"))
                .andExpect(jsonPath("$.roles[0]").value("ROLE_STUDENT"))
                .andReturn();
        logEvidence("GET /api/protected/profile (ROLE_STUDENT)", profile);

        MvcResult dashboard = mockMvc.perform(get("/api/students/dashboard")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user").value("student.test"))
                .andReturn();
        logEvidence("GET /api/students/dashboard (ROLE_STUDENT)", dashboard);

        MvcResult adminUsers = mockMvc.perform(get("/api/admin/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + studentToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andReturn();
        logEvidence("GET /api/admin/users (ROLE_STUDENT -> 403)", adminUsers);

        MvcResult adminOverview = mockMvc.perform(get("/api/admin/overview")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + studentToken))
                .andExpect(status().isForbidden())
                .andReturn();
        logEvidence("GET /api/admin/overview (ROLE_STUDENT -> 403)", adminOverview);
    }

    @Test
    void adminRoleCanAccessAllProtectedStudentAndAdminEndpoints() throws Exception {
        String adminToken = loginAndGetToken("admin.test", "AdminTest#2026");

        MvcResult profile = mockMvc.perform(get("/api/protected/profile")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("admin.test"))
                .andExpect(jsonPath("$.roles[0]").value("ROLE_ADMIN"))
                .andReturn();
        logEvidence("GET /api/protected/profile (ROLE_ADMIN)", profile);

        MvcResult dashboard = mockMvc.perform(get("/api/students/dashboard")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user").value("admin.test"))
                .andReturn();
        logEvidence("GET /api/students/dashboard (ROLE_ADMIN)", dashboard);

        MvcResult adminUsers = mockMvc.perform(get("/api/admin/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalUsers").value(2))
                .andReturn();
        logEvidence("GET /api/admin/users (ROLE_ADMIN)", adminUsers);

        MvcResult adminOverview = mockMvc.perform(get("/api/admin/overview")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeMode").value("STATELESS_JWT"))
                .andReturn();
        logEvidence("GET /api/admin/overview (ROLE_ADMIN)", adminOverview);
    }

    private String loginAndGetToken(String username, String password) throws Exception {
        String payload = "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}";
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        System.out.println("[EVIDENCE] POST /api/auth/login (" + username + ") -> HTTP "
                + result.getResponse().getStatus()
                + " | tokenType=" + json.get("tokenType").asText()
                + " | roles=" + json.get("roles")
                + " | expiresInSeconds=" + json.get("expiresInSeconds").asLong()
                + " | accessToken=<redacted-jwt>");
        return json.get("accessToken").asText();
    }

    private void logEvidence(String scenario, MvcResult result) throws Exception {
        System.out.println("[EVIDENCE] " + scenario + " -> HTTP "
                + result.getResponse().getStatus()
                + " | body=" + result.getResponse().getContentAsString());
    }
}
