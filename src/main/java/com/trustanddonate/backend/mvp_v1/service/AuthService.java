package com.trustanddonate.backend.mvp_v1.service;

import com.trustanddonate.backend.mvp_v1.dto.LoginResponse;
import com.trustanddonate.backend.mvp_v1.model.RefreshToken;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.model.Role;
import com.trustanddonate.backend.mvp_v1.repository.RefreshTokenRepository;
import com.trustanddonate.backend.mvp_v1.repository.UserRepository;
import com.trustanddonate.backend.mvp_v1.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final UserRepository userRepo;
    private final RefreshTokenRepository refreshRepo;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository userRepo,
            RefreshTokenRepository refreshRepo,
            JwtUtil jwtUtil,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepo = userRepo;
        this.refreshRepo = refreshRepo;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
    }

    // 🔐 LOGIN
    @Transactional   // 🔥 REQUIRED
    public LoginResponse login(String email, String password) {

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        // 🔥 DELETE requires transaction
        refreshRepo.deleteByUser(user);

        String accessToken =
                jwtUtil.generateAccessToken(
                        user.getEmail(),
                        user.getRole().name()
                );

        String refreshValue = jwtUtil.generateRefreshToken();

        RefreshToken rt = new RefreshToken();
        rt.setUser(user);
        rt.setToken(refreshValue);
        rt.setExpiry(LocalDateTime.now().plusDays(7));

        refreshRepo.save(rt);

        return new LoginResponse(accessToken, refreshValue);
    }

    // 🔓 LOGOUT
    @Transactional   // 🔥 REQUIRED
    public void logoutByRefreshToken(String token) {
        if (token != null) {
            refreshRepo.deleteByToken(token);
        }
    }
    @Transactional
    public void register(
        String name,
        String email,
        String password,
        Role role
        ) {
            if (userRepo.findByEmail(email).isPresent()) {
                throw new RuntimeException("Email already exists");
            }
            
            User user = new User();
            user.setName(name);
            user.setEmail(email);
            user.setPassword(passwordEncoder.encode(password));
            user.setRole(role);


            userRepo.save(user);
        }
    }
