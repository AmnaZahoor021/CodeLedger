package com.codeledger;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    private String uniqueEmail() {
        return "test-" + UUID.randomUUID() + "@example.com";
    }

    private String registrationJson(String email) {
        return """
                {
                    "name": "Test User",
                    "email": "%s",
                    "password": "SecurePass123"
                }
                """.formatted(email);
    }

    private String loginJson(String email, String password) {
        return """
                {
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(email, password);
    }

    @Test
    void registrationShouldSucceed() throws Exception {
        String email = uniqueEmail();

        mockMvc.perform(post("/api/auth/register")
                .contentType("application/json")
                .content(registrationJson(email)))
                .andExpect(status().is2xxSuccessful())
                .andExpect(jsonPath("$.email").value(email));
    }

    @Test
    void duplicateRegistrationShouldReturnConflict() throws Exception {
        String email = uniqueEmail();
        String request = registrationJson(email);

        mockMvc.perform(post("/api/auth/register")
                .contentType("application/json")
                .content(request))
                .andExpect(status().is2xxSuccessful());

        mockMvc.perform(post("/api/auth/register")
                .contentType("application/json")
                .content(request))
                .andExpect(status().isConflict());
    }

    @Test
    void loginShouldReturnAccessToken() throws Exception {
        String email = uniqueEmail();

        mockMvc.perform(post("/api/auth/register")
                .contentType("application/json")
                .content(registrationJson(email)))
                .andExpect(status().is2xxSuccessful());

        mockMvc.perform(post("/api/auth/login")
                .contentType("application/json")
                .content(loginJson(email, "SecurePass123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty());
    }

    @Test
    void invalidPasswordShouldReturnUnauthorized() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                .contentType("application/json")
                .content(loginJson(
                        "unknown@example.com",
                        "WrongPassword123"
                )))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void blankRegistrationFieldsShouldReturnBadRequest() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                .contentType("application/json")
                .content("""
                        {
                            "name": "",
                            "email": "invalid-email",
                            "password": ""
                        }
                        """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void protectedEndpointShouldRejectMissingToken() throws Exception {
        mockMvc.perform(get("/api/projects"))
                .andExpect(status().isUnauthorized());
    }
}
