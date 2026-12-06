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
class ProjectSecurityTests {

    @Autowired
    private MockMvc mockMvc;

    private String uniqueEmail() {
        return "user-" + UUID.randomUUID() + "@example.com";
    }

    private String registerAndLogin(String email) throws Exception {

        String registrationJson = """
                {
                    "name": "Project Test User",
                    "email": "%s",
                    "password": "SecurePass123"
                }
                """.formatted(email);

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registrationJson))
                .andExpect(status().is2xxSuccessful());

        String loginJson = """
                {
                    "email": "%s",
                    "password": "SecurePass123"
                }
                """.formatted(email);

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginJson))
                .andExpect(status().isOk())
                .andReturn();

        return extractValue(
                result.getResponse().getContentAsString(),
                "\"accessToken\"\\s*:\\s*\"([^\"]+)\""
        );
    }

    private String projectJson(String name, String description) {
        return """
                {
                    "name": "%s",
                    "description": "%s"
                }
                """.formatted(name, description);
    }

    private long createProject(String token) throws Exception {

        MvcResult result = mockMvc.perform(post("/api/projects")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(projectJson(
                        "Security Test Project",
                        "Testing project security"
                )))
                .andExpect(status().isCreated())
                .andReturn();

        return Long.parseLong(extractValue(
                result.getResponse().getContentAsString(),
                "\"id\"\\s*:\\s*(\\d+)"
        ));
    }

    private String extractValue(String response, String regex) {

        Matcher matcher = Pattern.compile(regex).matcher(response);

        if (!matcher.find()) {
            throw new IllegalStateException(
                    "Expected value not found in response: " + response
            );
        }

        return matcher.group(1);
    }

    @Test
    void projectCreationShouldSucceed() throws Exception {

        String token = registerAndLogin(uniqueEmail());

        mockMvc.perform(post("/api/projects")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(projectJson("My Project", "Test description")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("My Project"))
                .andExpect(jsonPath("$.userId").isNotEmpty());
    }

    @Test
    void userShouldRetrieveOwnProject() throws Exception {

        String token = registerAndLogin(uniqueEmail());
        long projectId = createProject(token);

        mockMvc.perform(get("/api/projects/" + projectId)
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(projectId));
    }

    @Test
    void userShouldUpdateOwnProject() throws Exception {

        String token = registerAndLogin(uniqueEmail());
        long projectId = createProject(token);

        mockMvc.perform(put("/api/projects/" + projectId)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(projectJson(
                        "Updated Project",
                        "Updated description"
                )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Project"));
    }

    @Test
    void userShouldDeleteOwnProject() throws Exception {

        String token = registerAndLogin(uniqueEmail());
        long projectId = createProject(token);

        mockMvc.perform(delete("/api/projects/" + projectId)
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/projects/" + projectId)
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    void anotherUserShouldNotAccessProject() throws Exception {

        String ownerToken = registerAndLogin(uniqueEmail());
        String otherUserToken = registerAndLogin(uniqueEmail());

        long projectId = createProject(ownerToken);

        mockMvc.perform(get("/api/projects/" + projectId)
                .header("Authorization", "Bearer " + otherUserToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/projects/" + projectId)
                .header("Authorization", "Bearer " + otherUserToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(projectJson(
                        "Unauthorized Update",
                        "Should not be allowed"
                )))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/projects/" + projectId)
                .header("Authorization", "Bearer " + otherUserToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void blankProjectNameShouldReturnBadRequest() throws Exception {

        String token = registerAndLogin(uniqueEmail());

        mockMvc.perform(post("/api/projects")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(projectJson("", "Invalid project")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unauthenticatedUserShouldNotCreateProject() throws Exception {

        mockMvc.perform(post("/api/projects")
                .contentType(MediaType.APPLICATION_JSON)
                .content(projectJson("Unauthorized", "No token")))
                .andExpect(status().isUnauthorized());
    }
}
