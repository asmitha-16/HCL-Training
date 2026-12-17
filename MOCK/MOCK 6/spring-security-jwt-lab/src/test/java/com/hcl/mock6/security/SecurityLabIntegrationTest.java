package com.hcl.mock6.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hcl.mock6.security.jwt.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityLabIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtService jwtService;

    @Test
    void publicHealthEndpoint_isAccessibleWithoutToken() throws Exception {
        mockMvc.perform(get("/api/public/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("UP")))
                .andExpect(jsonPath("$.access", is("PUBLIC")));
    }

    @Test
    void protectedEndpoints_requireAuthentication() throws Exception {
        mockMvc.perform(get("/api/profile"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status", is(401)));

        mockMvc.perform(get("/api/admin/audit"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status", is(401)));
    }

    @Test
    void login_rejectsInvalidCredentials() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"student1","password":"WrongPassword"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message", is("Invalid username or password")));
    }

    @Test
    void studentRole_canAccessProfileAndDashboard_butForbiddenOnAdminAudit() throws Exception {
        String studentToken = loginAndGetToken("student1", "StudentPass@123");

        mockMvc.perform(get("/api/profile")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username", is("student1")))
                .andExpect(jsonPath("$.access", is("AUTHENTICATED")));

        mockMvc.perform(get("/api/student/dashboard")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", containsString("student1")));

        mockMvc.perform(get("/api/admin/audit")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status", is(403)));
    }

    @Test
    void adminRole_canAccessAdminAuditEndpoint() throws Exception {
        String adminToken = loginAndGetToken("admin1", "AdminPass@123");

        mockMvc.perform(get("/api/admin/audit")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.requiredRole", is("ADMIN")));
    }

    @Test
    void tamperedJwt_isRejectedWith401() throws Exception {
        String studentToken = loginAndGetToken("student1", "StudentPass@123");
        String tamperedToken = studentToken.substring(0, studentToken.length() - 4) + "AAAA";

        mockMvc.perform(get("/api/profile")
                        .header("Authorization", "Bearer " + tamperedToken))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void sampleSyntheticJwt_canBeInspectedForHeaderClaimsAndSignature() {
        String sampleJwt = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9."
                + "eyJzdWIiOiJzdHVkZW50MSIsInJvbGVzIjpbIlNUVURFTlQiXSwiaXNzIjoiaGNsLW1vY2s2LWF1dGgiLCJhdWQiOiJzdHVkZW50LWFwaSIsImlhdCI6MTc2NTk1MDAwMCwiZXhwIjoxNzY1OTUzNjAwfQ."
                + "SAMPLE_SIGNATURE_SEGMENT_DO_NOT_REUSE";

        JwtService.InspectedJwt inspected = jwtService.inspectPartsWithoutSecret(sampleJwt);

        assertThat(inspected.headerJson()).contains("\"alg\":\"HS256\"", "\"typ\":\"JWT\"");
        assertThat(inspected.payloadJson()).contains("\"sub\":\"student1\"", "\"roles\":[\"STUDENT\"]", "\"iss\":\"hcl-mock6-auth\"");
        assertThat(inspected.signatureSegment()).isEqualTo("SAMPLE_SIGNATURE_SEGMENT_DO_NOT_REUSE");
    }

    private String loginAndGetToken(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("{\"username\":\"%s\",\"password\":\"%s\"}", username, password)))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("accessToken").asText();
    }
}
