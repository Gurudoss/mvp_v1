package com.trustanddonate.backend.mvp_v1.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.security.Key;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtUtil {

    // 🔐 SECRET FROM ENVIRONMENT VARIABLE (WITH FALLBACK FOR DEV ONLY)
    @Value("${jwt.secret:THIS_IS_A_256_BIT_SECRET_KEY_FOR_JWT_TRUST_AND_DONATE}")
    private String secretString;

    private static final long ACCESS_EXP = 1000 * 60 * 15; // 15 min
    private static final long REFRESH_EXP = 1000 * 60 * 60 * 24 * 7; // 7 days

    private Key key;

    @PostConstruct
    public void init() {
        this.key = Keys.hmacShaKeyFor(secretString.getBytes());
    }

    // 🔐 ACCESS TOKEN
    public String generateAccessToken(String email, String role) {
        return Jwts.builder()
                .setSubject(email)
                .claim("role", role)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + ACCESS_EXP))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    // 🔁 REFRESH TOKEN (RANDOM STRING)
    public String generateRefreshToken() {
        return UUID.randomUUID().toString()
             + UUID.randomUUID().toString();
    }

    public boolean validateAccessToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (JwtException e) {
            return false;
        }
    }

    public String extractEmail(String token) {
        return extractClaims(token).getSubject();
    }

    public String extractRole(String token) {
        return extractClaims(token).get("role", String.class);
    }

    private Claims extractClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
