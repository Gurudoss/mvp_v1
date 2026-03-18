package com.trustanddonate.backend.mvp_v1.service;

import com.trustanddonate.backend.mvp_v1.exception.AccountLockedException;
import com.trustanddonate.backend.mvp_v1.dto.LoginResponse;
import com.trustanddonate.backend.mvp_v1.exception.EmailAlreadyExistsException;
import com.trustanddonate.backend.mvp_v1.model.RefreshToken;
import com.trustanddonate.backend.mvp_v1.model.Role;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.repository.RefreshTokenRepository;
import com.trustanddonate.backend.mvp_v1.repository.UserRepository;
import com.trustanddonate.backend.mvp_v1.security.JwtUtil;
import com.trustanddonate.backend.mvp_v1.security.LoginAttemptService;
import org.springframework.transaction.annotation.Transactional;


import org.springframework.security.authentication.BadCredentialsException;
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
            PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil,
            RefreshTokenRepository refreshRepo,
            LoginAttemptService loginAttemptService
    ) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.refreshRepo = refreshRepo;
        this.loginAttemptService = loginAttemptService;
    }

    @Transactional
    public void register(String name, String email, String password, Role role) {
        // 🔒 SECURITY: Prevent user enumeration.
        // Instead of throwing an error that confirms a user exists, we silently return.
        // The controller will still send a 201 status, making it appear successful to an attacker.
        if (userRepo.existsByEmail(email)) {
            // Optionally, log this attempt for monitoring purposes.
            return;
        }

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);

        userRepo.save(user);
    }

    public LoginResponse login(String email, String password) {

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        // 🔒 Centralized lock check
        if (loginAttemptService.isLocked(user)) {
            throw new AccountLockedException("Account is locked due to too many failed login attempts.");
        }

        // ❌ Password wrong? Track failure.
        if (!passwordEncoder.matches(password, user.getPassword())) {
            loginAttemptService.loginFailed(user);
            throw new BadCredentialsException("Invalid email or password");
        }

        // ✅ Success
        loginAttemptService.loginSucceeded(user);

        // 🔄 Ensure single refresh token per user
        refreshRepo.deleteAllByUser(user);

        String accessToken =
                jwtUtil.generateAccessToken(user.getEmail(), user.getRole().name());

        String refreshToken = jwtUtil.generateRefreshToken();


        // Persist refresh token
        RefreshToken rt = new RefreshToken();
        rt.setUser(user);
        rt.setToken(refreshToken);
        rt.setExpiry(LocalDateTime.now().plusDays(7));
        refreshRepo.save(rt);

        return new LoginResponse(accessToken, refreshToken);
    }

    @Transactional
    public void logoutByRefreshToken(String token) {
        if (token != null) {
            refreshRepo.findByToken(token).ifPresent(refreshRepo::delete);
        }
    }
}
