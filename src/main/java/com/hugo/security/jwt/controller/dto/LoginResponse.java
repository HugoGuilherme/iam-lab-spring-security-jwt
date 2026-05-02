package com.hugo.security.jwt.controller.dto;

import java.time.Instant;

public class LoginResponse {

    private String token;
    private String tokenType;
    private long expiresInSeconds;
    private Instant expiresAt;

    public LoginResponse(String token, String tokenType, long expiresInSeconds, Instant expiresAt) {
        this.token = token;
        this.tokenType = tokenType;
        this.expiresInSeconds = expiresInSeconds;
        this.expiresAt = expiresAt;
    }

    public String getToken() {
        return token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public long getExpiresInSeconds() {
        return expiresInSeconds;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }
}
