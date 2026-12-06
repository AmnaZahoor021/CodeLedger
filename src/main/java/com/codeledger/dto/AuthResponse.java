package com.codeledger.dto;

public class AuthResponse {

    private String message;
    private Long userId;
    private String name;
    private String email;
    private String accessToken;

    // Registration response
    public AuthResponse(
            String message,
            Long userId,
            String name,
            String email) {

        this(message, userId, name, email, null);
    }

    // Login response
    public AuthResponse(
            String message,
            Long userId,
            String name,
            String email,
            String accessToken) {

        this.message = message;
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.accessToken = accessToken;
    }

    public String getMessage() {
        return message;
    }

    public Long getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getAccessToken() {
        return accessToken;
    }
}
