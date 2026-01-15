package com.trustanddonate.backend.mvp_v1.security;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtUtil {

    private static final String SECRET =
            "THIS_IS_A_VERY_SECRET_KEY_12345678901234567890";

    private static final long ACCESS_EXPIRY =
            15 * 60 * 1000; // 15 minutes

    private final Key key =
            Keys.hmacShaKeyFor(SECRET.getBytes());

    // 🔐 ACCESS TOKEN (JWT)
    public String generateAccessToken(String email, String role) {
        return Jwts.builder()
                .setSubject(email)
                .claim("role", role)
                .setIssuedAt(new Date())
                .setExpiration(
                        new Date(System.currentTimeMillis() + ACCESS_EXPIRY)
                )
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public boolean validateToken(String token) {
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
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    // 🔁 REFRESH TOKEN (RANDOM STRING)
    public String generateRefreshToken() {
        return UUID.randomUUID().toString()
             + UUID.randomUUID().toString();
    }
}
