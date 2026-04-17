package com.trustanddonate.backend.mvp_v1.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class LoginResponse {

    // ✅ "token" — frontend stores this in localStorage as "td_token"
    private String token;

    // Internal only — never serialized to body (goes in HttpOnly cookie)
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String refreshToken;

    // ✅ "user" — frontend reads user.id, user.name, user.email, user.role, user.createdAt
    private UserDto user;

    // Constructor used by AuthService — login (all three fields)
    public LoginResponse(String token, String refreshToken, UserDto user) {
        this.token = token;
        this.refreshToken = refreshToken;
        this.user = user;
    }

    // Constructor used by refresh endpoint (token only, no user needed)
    public LoginResponse(String token, String refreshToken) {
        this.token = token;
        this.refreshToken = refreshToken;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getRefreshToken() { return refreshToken; }
    public void setRefreshToken(String refreshToken) { this.refreshToken = refreshToken; }

    public UserDto getUser() { return user; }
    public void setUser(UserDto user) { this.user = user; }

    // ✅ Inner DTO — matches frontend User interface exactly
    public static class UserDto {
        private String id;
        private String name;
        private String email;
        private String role;       // "STUDENT" | "DONOR" | "ADMIN"
        private String createdAt;

        public UserDto() {}

        public UserDto(String id, String name, String email, String role, String createdAt) {
            this.id = id;
            this.name = name;
            this.email = email;
            this.role = role;
            this.createdAt = createdAt;
        }

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }

        public String getCreatedAt() { return createdAt; }
        public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    }
}