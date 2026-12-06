package com.codeledger;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TechnicalDebtSecurityTests {

    @Autowired
    private MockMvc mockMvc;

    private String uniqueEmail() {
        return "debt-" + UUID.randomUUID() + "@example.com";
    }

    private String registerAndLogin(String email) throws Exception {

        String registration = """
                {
                    "name": "Debt Test User",
                    "email": "%s",
                    "password": "SecurePass123"
                }
                """.formatted(email);

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registration))
                .andExpect(status().is2xxSuccessful());

        String login = """
                {
                    "email": "%s",
                    "password": "SecurePass123"
                }
                """.formatted(email);

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(login))
                .andExpect(status().isOk())
                .andReturn();

        return extractValue(
                result.getResponse().getContentAsString(),
                "\"accessToken\"\\s*:\\s*\"([^\"]+)\""
        );
    }

    private long createProject(String token) throws Exception {

        MvcResult result = mockMvc.perform(post("/api/projects")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "Technical Debt Test Project",
                            "description": "Testing technical debt dashboard"
                        }
                        """))
                .andExpect(status().isCreated())
                .andReturn();

        return Long.parseLong(extractValue(
                result.getResponse().getContentAsString(),
                "\"id\"\\s*:\\s*(\\d+)"
        ));
    }

    private long createSubmission(
            String token,
            long projectId) throws Exception {

        MvcResult result = mockMvc.perform(post(
                "/api/projects/" + projectId + "/submissions")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "fileName": "Main.java",
                            "language": "Java",
                            "sourceCode": "public class Main { public void test() { Runtime.getRuntime().exec(\\"ls\\"); } }"
                        }
                        """))
                .andExpect(status().isCreated())
                .andReturn();

        return Long.parseLong(extractValue(
                result.getResponse().getContentAsString(),
                "\"id\"\\s*:\\s*(\\d+)"
        ));
    }

    private void createReview(
            String token,
            long projectId,
            long submissionId) throws Exception {

        mockMvc.perform(post(
                "/api/projects/" + projectId
                        + "/submissions/" + submissionId + "/reviews")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated());
    }

    private String debtUrl(long projectId) {
        return "/api/projects/" + projectId + "/technical-debt";
    }

    private String extractValue(String response, String regex) {

        Matcher matcher = Pattern.compile(regex).matcher(response);

        if (!matcher.find()) {
            throw new IllegalStateException(
                    "Expected value not found: " + response
            );
        }

        return matcher.group(1);
    }

    @Test
    void projectOwnerShouldRetrieveTechnicalDebtDashboard()
            throws Exception {

        String token = registerAndLogin(uniqueEmail());

        long projectId = createProject(token);
        long submissionId = createSubmission(token, projectId);

        createReview(token, projectId, submissionId);

        mockMvc.perform(get(debtUrl(projectId))
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectId").value(projectId))
                .andExpect(jsonPath("$.projectName")
                        .value("Technical Debt Test Project"))
                .andExpect(jsonPath("$.totalSubmissions").value(1))
                .andExpect(jsonPath("$.reviewedSubmissions").value(1))
                .andExpect(jsonPath("$.totalFindings").isNumber())
                .andExpect(jsonPath("$.criticalFindings").isNumber())
                .andExpect(jsonPath("$.highFindings").isNumber())
                .andExpect(jsonPath("$.mediumFindings").isNumber())
                .andExpect(jsonPath("$.lowFindings").isNumber())
                .andExpect(jsonPath("$.averageQualityScore").isNumber())
                .andExpect(jsonPath("$.debtPoints").isNumber())
                .andExpect(jsonPath("$.debtLevel").isNotEmpty());
    }

    @Test
    void projectOwnerShouldReceiveZeroMetricsForEmptyProject()
            throws Exception {

        String token = registerAndLogin(uniqueEmail());

        long projectId = createProject(token);

        mockMvc.perform(get(debtUrl(projectId))
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSubmissions").value(0))
                .andExpect(jsonPath("$.reviewedSubmissions").value(0))
                .andExpect(jsonPath("$.totalFindings").value(0))
                .andExpect(jsonPath("$.debtPoints").value(0))
                .andExpect(jsonPath("$.debtLevel").value("LOW"))
                .andExpect(jsonPath("$.trend").value("INSUFFICIENT_DATA"));
    }

    @Test
    void anotherUserShouldNotAccessTechnicalDebtDashboard()
            throws Exception {

        String ownerToken = registerAndLogin(uniqueEmail());
        String otherToken = registerAndLogin(uniqueEmail());

        long projectId = createProject(ownerToken);

        mockMvc.perform(get(debtUrl(projectId))
                .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void unauthenticatedUserShouldNotAccessTechnicalDebtDashboard()
            throws Exception {

        mockMvc.perform(get(debtUrl(1L)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnNotFoundForNonexistentProject()
            throws Exception {

        String token = registerAndLogin(uniqueEmail());

        mockMvc.perform(get(debtUrl(999999L))
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }
}
