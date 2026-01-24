package com.trustanddonate.backend.mvp_v1.service;

import com.trustanddonate.backend.mvp_v1.dto.LoginResponse;
import com.trustanddonate.backend.mvp_v1.model.RefreshToken;
import com.trustanddonate.backend.mvp_v1.model.Role;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.repository.RefreshTokenRepository;
import com.trustanddonate.backend.mvp_v1.repository.UserRepository;
import com.trustanddonate.backend.mvp_v1.security.JwtUtil;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final UserRepository userRepo;
    private final RefreshTokenRepository refreshRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(
            UserRepository userRepo,
            RefreshTokenRepository refreshRepo,
            PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil
    ) {
        this.userRepo = userRepo;
        this.refreshRepo = refreshRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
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

    // ================= LOGIN (DAY 31 HARDENED) =================
    public LoginResponse login(String email, String password) {

        // 🐢 Slow brute-force
        try { Thread.sleep(1000); } catch (InterruptedException ignored) {}

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));

        // 🔒 Check lock
        if (user.isAccountLocked()) {
            if (user.getLockUntil() != null &&
                user.getLockUntil().isBefore(LocalDateTime.now())) {

                user.setAccountLocked(false);
                user.setFailedLoginAttempts(0);
                user.setLockUntil(null);
                userRepo.save(user);
            } else {
                throw new RuntimeException("Invalid credentials");
            }
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {

            int attempts = user.getFailedLoginAttempts() + 1;
            user.setFailedLoginAttempts(attempts);

            if (attempts >= 5) {
                user.setAccountLocked(true);
                user.setLockUntil(LocalDateTime.now().plusMinutes(15));
            }

            userRepo.save(user);
            throw new RuntimeException("Invalid credentials");
        }

        // ✅ Success
        user.setFailedLoginAttempts(0);
        user.setAccountLocked(false);
        user.setLockUntil(null);
        userRepo.save(user);

        String access =
                jwtUtil.generateAccessToken(user.getEmail(), user.getRole().name());
        String refresh = jwtUtil.generateRefreshToken();

        RefreshToken rt = new RefreshToken();
        rt.setUser(user);
        rt.setToken(refresh);
        rt.setExpiry(LocalDateTime.now().plusDays(7));
        refreshRepo.save(rt);

        return new LoginResponse(access, refresh);
    }

    // ================= LOGOUT =================
    public void logoutByRefreshToken(String token) {
        if (token != null) {
            refreshRepo.findByToken(token)
                    .ifPresent(refreshRepo::delete);
        }
    }
}
