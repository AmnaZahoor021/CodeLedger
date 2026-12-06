package com.codeledger.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTests {

    private static final String SECRET =
            "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=";

    private static final long EXPIRATION_MS = 900000;

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(SECRET, EXPIRATION_MS);
    }

    @Test
    void shouldGenerateAndExtractEmailFromToken() {
        String email = "test@example.com";

        String token = jwtService.generateToken(email);

        assertNotNull(token);
        assertEquals(email, jwtService.extractEmail(token));
    }

    @Test
    void shouldAcceptValidTokenForCorrectEmail() {
        String email = "test@example.com";

        String token = jwtService.generateToken(email);

        assertTrue(jwtService.isTokenValid(token, email));
    }

    @Test
    void shouldRejectTokenForDifferentEmail() {
        String token = jwtService.generateToken("test@example.com");

        assertFalse(
                jwtService.isTokenValid(token, "another@example.com")
        );
    }

    @Test
    void shouldRejectExpiredToken() {
        JwtService expiredJwtService = new JwtService(SECRET, -1000);

        String token =
                expiredJwtService.generateToken("test@example.com");

        assertFalse(
                expiredJwtService.isTokenValid(token, "test@example.com")
        );
    }

    @Test
    void shouldRejectMalformedToken() {
        assertFalse(
                jwtService.isTokenValid("this-is-not-a-valid-token",
                        "test@example.com")
        );
    }

    @Test
    void shouldRejectTokenSignedWithDifferentSecret() {
        String token = jwtService.generateToken("test@example.com");

        String differentSecret =
                "YWJjZGVmMDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODk=";

        JwtService anotherJwtService =
                new JwtService(differentSecret, EXPIRATION_MS);

        assertFalse(
                anotherJwtService.isTokenValid(token, "test@example.com")
        );
    }

    @Test
    void shouldRejectNullToken() {
        assertFalse(
                jwtService.isTokenValid(null, "test@example.com")
        );
    }
}
