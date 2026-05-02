package com.hugo.security.jwt.security;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    private static final String SECRET =
            "minha-chave-super-secreta-para-estudo-com-pelo-menos-32-caracteres";

    private final long expirationInMillis;

    public JwtService(@Value("${jwt.expiration-in-millis:3600000}") long expirationInMillis) {
        this.expirationInMillis = expirationInMillis;
    }

    public long getExpirationInSeconds() {
        return expirationInMillis / 1000;
    }

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(String username, String role) {
        Instant now = Instant.now();

        return generateToken(username, role, now);
    }

    public String generateToken(String username, String role, Instant issuedAt) {
        Instant expiresAt = calculateExpiration(issuedAt);

        return Jwts.builder()
                .subject(username)
                .claim("role", role)
                .issuedAt(Date.from(issuedAt))
                .expiration(Date.from(expiresAt))
                .signWith(getSigningKey())
                .compact();
    }

    public Instant calculateExpiration(Instant issuedAt) {
        return issuedAt.plusMillis(expirationInMillis);
    }

    public String extractUsername(String token) {
        return extractClaims(token).getSubject();
    }

    public String extractRole(String token) {
        return extractClaims(token).get("role", String.class);
    }

    public boolean isTokenValid(String token) {
        try {
            extractClaims(token);
            return true;
        } catch (Exception exception) {
            return false;
        }
    }

    private Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
