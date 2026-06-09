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
import com.trustanddonate.backend.mvp_v1.service.EmailService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final UserRepository userRepo;
    private final RefreshTokenRepository refreshRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final LoginAttemptService loginAttemptService;
    private final EmailService emailService;

    public AuthService(
            UserRepository userRepo,
            PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil,
            RefreshTokenRepository refreshRepo,
            LoginAttemptService loginAttemptService,
            EmailService emailService
    ) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.refreshRepo = refreshRepo;
        this.loginAttemptService = loginAttemptService;
        this.emailService = emailService;
    }

    @Transactional
    public void register(String name, String email, String password, Role role) {
        // Silent return to prevent user enumeration attacks
        if (userRepo.existsByEmail(email)) return;

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        userRepo.save(user);
    }

    // ✅ FIX: returns LoginResponse with token + refreshToken + user DTO
    public LoginResponse login(String email, String password) {

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (loginAttemptService.isLocked(user)) {
            throw new AccountLockedException("Account locked due to too many failed attempts.");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            loginAttemptService.loginFailed(user);
            throw new BadCredentialsException("Invalid email or password");
        }

        loginAttemptService.loginSucceeded(user);

        // Single refresh token per user
        refreshRepo.deleteAllByUser(user);

        String accessToken = jwtUtil.generateAccessToken(user.getEmail(), user.getRole().name());
        String refreshToken = jwtUtil.generateRefreshToken();

        RefreshToken rt = new RefreshToken();
        rt.setUser(user);
        rt.setToken(refreshToken);
        rt.setExpiry(LocalDateTime.now().plusDays(7));
        refreshRepo.save(rt);

        // ✅ Build user DTO — frontend reads: token, user.id, user.name, user.email, user.role, user.createdAt
        LoginResponse.UserDto userDto = new LoginResponse.UserDto(
                String.valueOf(user.getId()),
                user.getName(),
                user.getEmail(),
                user.getRole().name(),
                user.getCreatedAt() != null ? user.getCreatedAt().toString() : null
        );

        return new LoginResponse(accessToken, refreshToken, userDto);
    }

    public void forgotPassword(
        String email
) {

    User user =
        userRepo.findByEmail(email)
            .orElseThrow(() ->
                new RuntimeException(
                    "User not found"
                )
            );

    String otp =
        String.valueOf(
            (int)(
                Math.random() * 900000
            ) + 100000
        );

    user.setResetOtp(otp);

    user.setResetOtpExpiry(
        LocalDateTime.now().plusMinutes(10)
    );

    userRepo.save(user);

    emailService.sendOtp(
        email,
        otp
    );
}

public void verifyOtp(
        String email,
        String otp
) {

    User user =
        userRepo.findByEmail(email)
            .orElseThrow();

    if (
        !otp.equals(user.getResetOtp())
    ) {

        throw new RuntimeException(
            "Invalid OTP"
        );
    }

    if (
        user.getResetOtpExpiry()
            .isBefore(LocalDateTime.now())
    ) {

        throw new RuntimeException(
            "OTP expired"
        );
    }
}

public void resetPassword(

        String email,
        String otp,
        String newPassword

) {

    verifyOtp(email, otp);

    User user =
        userRepo.findByEmail(email)
            .orElseThrow();

    user.setPassword(
        passwordEncoder.encode(
            newPassword
        )
    );

    user.setResetOtp(null);
    user.setResetOtpExpiry(null);

    userRepo.save(user);
}

    @Transactional
    public void logoutByRefreshToken(String token) {
        if (token != null) {
            refreshRepo.findByToken(token).ifPresent(refreshRepo::delete);
        }
    }
}