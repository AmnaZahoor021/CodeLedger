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
class SubmissionSecurityTests {

    @Autowired
    private MockMvc mockMvc;

    private String uniqueEmail() {
        return "user-" + UUID.randomUUID() + "@example.com";
    }

    private String registerAndLogin(String email) throws Exception {

        String registration = """
                {
                    "name": "Submission Test User",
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
                            "name": "Submission Test Project",
                            "description": "Testing code submissions"
                        }
                        """))
                .andExpect(status().isCreated())
                .andReturn();

        return Long.parseLong(extractValue(
                result.getResponse().getContentAsString(),
                "\"id\"\\s*:\\s*(\\d+)"
        ));
    }

    private String submissionJson(
            String fileName,
            String language,
            String sourceCode) {

        return """
                {
                    "fileName": "%s",
                    "language": "%s",
                    "sourceCode": "%s"
                }
                """.formatted(fileName, language, sourceCode);
    }

    private void submitCode(
            String token,
            long projectId,
            String fileName,
            String language,
            String sourceCode) throws Exception {

        mockMvc.perform(post(
                "/api/projects/" + projectId + "/submissions")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(submissionJson(
                        fileName, language, sourceCode
                )))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.language").value(language));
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
    void codeSubmissionShouldSucceed() throws Exception {

        String token = registerAndLogin(uniqueEmail());
        long projectId = createProject(token);

        mockMvc.perform(post(
                "/api/projects/" + projectId + "/submissions")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(submissionJson(
                        "Main.java",
                        "Java",
                        "public class Main {}"
                )))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fileName").value("Main.java"))
                .andExpect(jsonPath("$.language").value("Java"))
                .andExpect(jsonPath("$.projectId").value(projectId));
    }

    @Test
    void userShouldRetrieveOwnSubmissions() throws Exception {

        String token = registerAndLogin(uniqueEmail());
        long projectId = createProject(token);

        submitCode(token, projectId,
                "Main.java", "Java", "public class Main {}");

        mockMvc.perform(get(
                "/api/projects/" + projectId + "/submissions")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void anotherUserShouldNotSubmitCodeToProject() throws Exception {

        String ownerToken = registerAndLogin(uniqueEmail());
        String otherToken = registerAndLogin(uniqueEmail());

        long projectId = createProject(ownerToken);

        mockMvc.perform(post(
                "/api/projects/" + projectId + "/submissions")
                .header("Authorization", "Bearer " + otherToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(submissionJson(
                        "Unauthorized.java",
                        "Java",
                        "class Unauthorized {}"
                )))
                .andExpect(status().isForbidden());
    }

    @Test
    void anotherUserShouldNotRetrieveProjectSubmissions()
            throws Exception {

        String ownerToken = registerAndLogin(uniqueEmail());
        String otherToken = registerAndLogin(uniqueEmail());

        long projectId = createProject(ownerToken);

        mockMvc.perform(get(
                "/api/projects/" + projectId + "/submissions")
                .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void blankFileNameShouldReturnBadRequest() throws Exception {

        String token = registerAndLogin(uniqueEmail());
        long projectId = createProject(token);

        mockMvc.perform(post(
                "/api/projects/" + projectId + "/submissions")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(submissionJson(
                        "", "Java", "class Main {}"
                )))
                .andExpect(status().isBadRequest());
    }

    @Test
    void blankLanguageShouldReturnBadRequest() throws Exception {

        String token = registerAndLogin(uniqueEmail());
        long projectId = createProject(token);

        mockMvc.perform(post(
                "/api/projects/" + projectId + "/submissions")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(submissionJson(
                        "Main.java", "", "class Main {}"
                )))
                .andExpect(status().isBadRequest());
    }

    @Test
    void emptySourceCodeShouldReturnBadRequest() throws Exception {

        String token = registerAndLogin(uniqueEmail());
        long projectId = createProject(token);

        mockMvc.perform(post(
                "/api/projects/" + projectId + "/submissions")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(submissionJson(
                        "Main.java", "Java", ""
                )))
                .andExpect(status().isBadRequest());
    }

    @Test
    void oversizedFileNameShouldReturnBadRequest() throws Exception {

        String token = registerAndLogin(uniqueEmail());
        long projectId = createProject(token);

        mockMvc.perform(post(
                "/api/projects/" + projectId + "/submissions")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(submissionJson(
                        "a".repeat(256), "Java", "class Main {}"
                )))
                .andExpect(status().isBadRequest());
    }

    @Test
    void oversizedLanguageShouldReturnBadRequest() throws Exception {

        String token = registerAndLogin(uniqueEmail());
        long projectId = createProject(token);

        mockMvc.perform(post(
                "/api/projects/" + projectId + "/submissions")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(submissionJson(
                        "Main.java", "a".repeat(51), "class Main {}"
                )))
                .andExpect(status().isBadRequest());
    }

    @Test
    void oversizedSourceCodeShouldReturnBadRequest() throws Exception {

        String token = registerAndLogin(uniqueEmail());
        long projectId = createProject(token);

        mockMvc.perform(post(
                "/api/projects/" + projectId + "/submissions")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(submissionJson(
                        "Main.java", "Java", "a".repeat(100001)
                )))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unauthenticatedUserShouldNotSubmitCode() throws Exception {

        mockMvc.perform(post(
                "/api/projects/1/submissions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(submissionJson(
                        "Main.java", "Java", "class Main {}"
                )))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void javaLanguageShouldBeAccepted() throws Exception {

        String token = registerAndLogin(uniqueEmail());
        long projectId = createProject(token);

        submitCode(token, projectId,
                "Main.java", "Java", "public class Main {}");
    }

    @Test
    void pythonLanguageShouldBeAccepted() throws Exception {

        String token = registerAndLogin(uniqueEmail());
        long projectId = createProject(token);

        submitCode(token, projectId,
                "main.py", "Python", "print('Hello World')");
    }

    @Test
    void htmlLanguageShouldBeAccepted() throws Exception {

        String token = registerAndLogin(uniqueEmail());
        long projectId = createProject(token);

        submitCode(token, projectId,
                "index.html", "HTML",
                "<html><body><h1>Hello</h1></body></html>");
    }

    @Test
    void javascriptLanguageShouldBeRejected() throws Exception {

        String token = registerAndLogin(uniqueEmail());
        long projectId = createProject(token);

        mockMvc.perform(post(
                "/api/projects/" + projectId + "/submissions")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(submissionJson(
                        "script.js",
                        "JavaScript",
                        "console.log('Hello World');"
                )))
                .andExpect(status().isBadRequest());
    }
}
