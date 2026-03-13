package com.trustanddonate.backend.mvp_v1.service;

import com.trustanddonate.backend.mvp_v1.dto.LoginResponse;
import com.trustanddonate.backend.mvp_v1.exception.EmailAlreadyExistsException;
import com.trustanddonate.backend.mvp_v1.model.RefreshToken;
import com.trustanddonate.backend.mvp_v1.model.Role;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.repository.RefreshTokenRepository;
import com.trustanddonate.backend.mvp_v1.repository.UserRepository;
import com.trustanddonate.backend.mvp_v1.security.JwtUtil;
<<<<<<< HEAD
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
=======
import com.trustanddonate.backend.mvp_v1.security.LoginAttemptService;

>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final UserRepository userRepo;
<<<<<<< HEAD
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authManager;
    private final JwtUtil jwtUtil;
    private final RefreshTokenRepository refreshRepo;

    public AuthService(
            UserRepository userRepo,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authManager,
            JwtUtil jwtUtil,
            RefreshTokenRepository refreshRepo
    ) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.authManager = authManager;
        this.jwtUtil = jwtUtil;
        this.refreshRepo = refreshRepo;
    }

    @Transactional
    public void register(String name, String email, String password, Role role) {
        if (userRepo.findByEmail(email).isPresent()) {
            throw new EmailAlreadyExistsException("Email already exists: " + email);
        }

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);

        userRepo.save(user);
    }

    public LoginResponse login(String email, String password) {
        Authentication authentication = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password)
        );
=======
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
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005

        User user = userRepo.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found after successful authentication: " + authentication.getName()));

        String accessToken = jwtUtil.generateAccessToken(user.getEmail(), user.getRole().name());
        String refreshToken = jwtUtil.generateRefreshToken();

        // Persist refresh token
        RefreshToken rt = new RefreshToken();
        rt.setUser(user);
        rt.setToken(refreshToken);
        rt.setExpiry(LocalDateTime.now().plusDays(7));
        refreshRepo.save(rt);

        return new LoginResponse(accessToken, refreshToken);
    }

<<<<<<< HEAD
    @Transactional
    public void logoutByRefreshToken(String token) {
        if (token != null) {
            refreshRepo.findByToken(token).ifPresent(refreshRepo::delete);
        }
    }
}
=======
    // ================= LOGOUT =================
    public void logoutByRefreshToken(String token) {
        if (token != null) {
            refreshRepo.findByToken(token)
                    .ifPresent(refreshRepo::delete);
        }
    }
}
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005
