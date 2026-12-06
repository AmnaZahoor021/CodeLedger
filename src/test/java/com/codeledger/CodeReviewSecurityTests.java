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
class CodeReviewSecurityTests {

    @Autowired
    private MockMvc mockMvc;

    private String uniqueEmail() {
        return "review-" + UUID.randomUUID() + "@example.com";
    }

    private String registerAndLogin(String email) throws Exception {

        String registration = """
                {
                    "name": "Review Test User",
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
                            "name": "Review Test Project",
                            "description": "Testing code review security"
                        }
                        """))
                .andExpect(status().isCreated())
                .andReturn();

        return Long.parseLong(extractValue(
                result.getResponse().getContentAsString(),
                "\"id\"\\s*:\\s*(\\d+)"
        ));
    }

    private long createSubmission(String token, long projectId)
            throws Exception {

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

    private long createReview(
            String token,
            long projectId,
            long submissionId) throws Exception {

        MvcResult result = mockMvc.perform(post(
                reviewUrl(projectId, submissionId))
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated())
                .andReturn();

        return Long.parseLong(extractValue(
                result.getResponse().getContentAsString(),
                "\"id\"\\s*:\\s*(\\d+)"
        ));
    }

    private String reviewUrl(long projectId, long submissionId) {
        return "/api/projects/" + projectId
                + "/submissions/" + submissionId + "/reviews";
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
    void userShouldCreateReviewForOwnSubmission() throws Exception {

        String token = registerAndLogin(uniqueEmail());
        long projectId = createProject(token);
        long submissionId = createSubmission(token, projectId);

        mockMvc.perform(post(reviewUrl(projectId, submissionId))
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.submissionId").value(submissionId))
                .andExpect(jsonPath("$.qualityScore").isNumber())
                .andExpect(jsonPath("$.summary").isNotEmpty())
                .andExpect(jsonPath("$.findings").isArray());
    }

    @Test
    void userShouldRetrieveOwnReviewHistoryAndDetails()
            throws Exception {

        String token = registerAndLogin(uniqueEmail());
        long projectId = createProject(token);
        long submissionId = createSubmission(token, projectId);

        long reviewId = createReview(token, projectId, submissionId);

        mockMvc.perform(get(reviewUrl(projectId, submissionId))
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(reviewId));

        mockMvc.perform(get(
                reviewUrl(projectId, submissionId) + "/" + reviewId)
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(reviewId))
                .andExpect(jsonPath("$.submissionId").value(submissionId));
    }

    @Test
    void anotherUserShouldNotCreateReviewForSubmission()
            throws Exception {

        String ownerToken = registerAndLogin(uniqueEmail());
        String otherToken = registerAndLogin(uniqueEmail());

        long projectId = createProject(ownerToken);
        long submissionId = createSubmission(ownerToken, projectId);

        mockMvc.perform(post(reviewUrl(projectId, submissionId))
                .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void anotherUserShouldNotRetrieveReviewHistoryOrDetails()
            throws Exception {

        String ownerToken = registerAndLogin(uniqueEmail());
        String otherToken = registerAndLogin(uniqueEmail());

        long projectId = createProject(ownerToken);
        long submissionId = createSubmission(ownerToken, projectId);

        long reviewId = createReview(
                ownerToken, projectId, submissionId
        );

        mockMvc.perform(get(reviewUrl(projectId, submissionId))
                .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get(
                reviewUrl(projectId, submissionId) + "/" + reviewId)
                .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void unauthenticatedUserShouldNotCreateReview()
            throws Exception {

        mockMvc.perform(post(
                "/api/projects/1/submissions/1/reviews"))
                .andExpect(status().isUnauthorized());
    }

}
