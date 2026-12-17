package com.hcl.assignment6.student.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class StudentControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllStudents_returnsSeededAndFilteredRecords() throws Exception {
        mockMvc.perform(get("/api/v1/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(5))))
                .andExpect(jsonPath("$[*].studentCode", hasItem("STU-001")));

        mockMvc.perform(get("/api/v1/students")
                        .param("department", "Computer Science")
                        .param("minMarks", "80"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].studentCode", is("STU-001")));
    }

    @Test
    void getStudentByCode_andById_returnStudent() throws Exception {
        MvcResult byCode = mockMvc.perform(get("/api/v1/students/code/stu-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName", is("Aarav Sharma")))
                .andExpect(jsonPath("$.grade", is("A+")))
                .andReturn();

        JsonNode json = objectMapper.readTree(byCode.getResponse().getContentAsString());
        long id = json.get("id").asLong();

        mockMvc.perform(get("/api/v1/students/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentCode", is("STU-001")));
    }

    @Test
    void createUpdatePatchDeleteStudent_fullLifecycle() throws Exception {
        String createPayload = """
                {
                  "studentCode": "STU-101",
                  "fullName": "Priya Sundaram",
                  "email": "priya.sundaram@hcl.edu",
                  "department": "Computer Science",
                  "enrollmentYear": 2025,
                  "marks": 91
                }
                """;

        MvcResult created = mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/students/")))
                .andExpect(jsonPath("$.studentCode", is("STU-101")))
                .andExpect(jsonPath("$.grade", is("A+")))
                .andExpect(jsonPath("$.status", is("ACTIVE")))
                .andReturn();

        long createdId = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();

        String updatePayload = """
                {
                  "studentCode": "STU-101",
                  "fullName": "Priya S. Iyer",
                  "email": "priya.iyer@hcl.edu",
                  "department": "Data Science",
                  "enrollmentYear": 2025,
                  "marks": 84,
                  "status": "ACTIVE"
                }
                """;

        mockMvc.perform(put("/api/v1/students/{id}", createdId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName", is("Priya S. Iyer")))
                .andExpect(jsonPath("$.department", is("Data Science")))
                .andExpect(jsonPath("$.grade", is("A")));

        String patchPayload = """
                {
                  "marks": 97,
                  "status": "GRADUATED"
                }
                """;

        mockMvc.perform(patch("/api/v1/students/{id}", createdId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.marks", is(97)))
                .andExpect(jsonPath("$.grade", is("A+")))
                .andExpect(jsonPath("$.status", is("GRADUATED")));

        mockMvc.perform(delete("/api/v1/students/{id}", createdId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/students/{id}", createdId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")));
    }

    @Test
    void createStudent_withInvalidPayload_returnsStructuredValidationErrors() throws Exception {
        String invalidPayload = """
                {
                  "studentCode": "bad",
                  "fullName": "",
                  "email": "not-an-email",
                  "department": "A",
                  "enrollmentYear": 2010,
                  "marks": 150
                }
                """;

        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.fieldErrors.studentCode").exists())
                .andExpect(jsonPath("$.fieldErrors.fullName").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.department").exists())
                .andExpect(jsonPath("$.fieldErrors.enrollmentYear").exists())
                .andExpect(jsonPath("$.fieldErrors.marks").exists());
    }

    @Test
    void createStudent_withDuplicateCode_returnsConflict409() throws Exception {
        String duplicatePayload = """
                {
                  "studentCode": "STU-001",
                  "fullName": "Duplicate Student",
                  "email": "unique.email@hcl.edu",
                  "department": "Computer Science",
                  "enrollmentYear": 2024,
                  "marks": 85
                }
                """;

        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicatePayload))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)))
                .andExpect(jsonPath("$.message", containsString("STU-001")));
    }

    @Test
    void patchStudent_withEmptyBody_returnsBadRequest400() throws Exception {
        long id = objectMapper.readTree(
                mockMvc.perform(get("/api/v1/students/code/STU-001"))
                        .andReturn()
                        .getResponse()
                        .getContentAsString()
        ).get("id").asLong();

        mockMvc.perform(patch("/api/v1/students/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.message", containsString("at least one updatable field")));
    }

    @Test
    void invalidPathVariableAndTypeMismatch_returnBadRequest400() throws Exception {
        mockMvc.perform(get("/api/v1/students/0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));

        mockMvc.perform(get("/api/v1/students/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
    }

    @Test
    void openApiSpecificationEndpoint_isAccessible() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi", containsString("3.")))
                .andExpect(jsonPath("$.info.title", is("Student Record Management REST API")))
                .andExpect(jsonPath("$.paths['/api/v1/students']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/students/{id}']").exists());
    }
}
