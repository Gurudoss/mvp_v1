package com.trustanddonate.backend.mvp_v1.service;

import com.trustanddonate.backend.mvp_v1.dto.LoginResponse;
import com.trustanddonate.backend.mvp_v1.model.RefreshToken;
import com.trustanddonate.backend.mvp_v1.model.Role;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.repository.RefreshTokenRepository;
import com.trustanddonate.backend.mvp_v1.repository.UserRepository;
import com.trustanddonate.backend.mvp_v1.security.JwtUtil;
import com.trustanddonate.backend.mvp_v1.security.LoginAttemptService;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final UserRepository userRepo;
    private final RefreshTokenRepository refreshRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final LoginAttemptService loginAttemptService;

    public AuthService(
            UserRepository userRepo,
            RefreshTokenRepository refreshRepo,
            PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil,
            LoginAttemptService loginAttemptService
    ) {
        this.userRepo = userRepo;
        this.refreshRepo = refreshRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.loginAttemptService = loginAttemptService;
    }

    // ================= REGISTER =================
    public void register(String name, String email, String password, Role role) {

        if (userRepo.findByEmail(email).isPresent()) {
            throw new RuntimeException("Email already registered");
        }

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);

        userRepo.save(user);
    }

    // ================= LOGIN (DAY 32 CLEAN) =================
    public LoginResponse login(String email, String password) {

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));

        // 🔒 Centralized lock check
        if (loginAttemptService.isLocked(user)) {
            throw new RuntimeException("Invalid credentials");
        }

        // ❌ Password wrong
        if (!passwordEncoder.matches(password, user.getPassword())) {
            loginAttemptService.loginFailed(user);
            throw new RuntimeException("Invalid credentials");
        }

        // ✅ Success
        loginAttemptService.loginSucceeded(user);

        // 🔄 Ensure single refresh token per user
        refreshRepo.deleteAllByUser(user);

        String accessToken =
                jwtUtil.generateAccessToken(user.getEmail(), user.getRole().name());

        String refreshToken = jwtUtil.generateRefreshToken();

        RefreshToken rt = new RefreshToken();
        rt.setUser(user);
        rt.setToken(refreshToken);
        rt.setExpiry(LocalDateTime.now().plusDays(7));
        refreshRepo.save(rt);

        return new LoginResponse(accessToken, refreshToken);
    }

    // ================= LOGOUT =================
    public void logoutByRefreshToken(String token) {
        if (token != null) {
            refreshRepo.findByToken(token)
                    .ifPresent(refreshRepo::delete);
        }
    }
}
