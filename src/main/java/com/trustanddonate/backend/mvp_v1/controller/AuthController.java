package com.trustanddonate.backend.mvp_v1.controller;

import com.trustanddonate.backend.mvp_v1.dto.RegisterRequest;
import com.trustanddonate.backend.mvp_v1.model.Role;
import com.trustanddonate.backend.mvp_v1.dto.LoginRequest;
import com.trustanddonate.backend.mvp_v1.dto.LoginResponse;
import com.trustanddonate.backend.mvp_v1.model.RefreshToken;
import com.trustanddonate.backend.mvp_v1.repository.RefreshTokenRepository;
import com.trustanddonate.backend.mvp_v1.security.JwtUtil;
import com.trustanddonate.backend.mvp_v1.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final RefreshTokenRepository refreshRepo;
    private final JwtUtil jwtUtil;

    @Value("${app.security.cookie.secure:false}")
    private boolean secureCookie;

    public AuthController(AuthService authService, RefreshTokenRepository refreshRepo, JwtUtil jwtUtil) {
        this.authService = authService;
        this.refreshRepo = refreshRepo;
        this.jwtUtil = jwtUtil;
    }

    // ✅ REGISTER
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        if (request.getRole() == Role.ADMIN) {
            return ResponseEntity.status(403).body(Map.of("error", "Admin registration is restricted."));
        }
        authService.register(request.getName(), request.getEmail(), request.getPassword(), request.getRole());
        return ResponseEntity.status(201).body(Map.of("message", "User registered"));
    }

    // ✅ LOGIN — FIX: returns { token, user } matching frontend expectation
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request, HttpServletResponse response) {
        // authService.login() now returns LoginResponse with token + user populated
        LoginResponse loginResponse = authService.login(request.getEmail(), request.getPassword());

        // Refresh token goes in HttpOnly cookie only — never in body
        Cookie cookie = new Cookie("refreshToken", loginResponse.getRefreshToken());
        cookie.setHttpOnly(true);
        cookie.setSecure(secureCookie);
        cookie.setPath("/auth/refresh");
        cookie.setMaxAge(7 * 24 * 60 * 60);
        response.addCookie(cookie);

        // ✅ Return { token, user } — frontend reads token + user from this
        return ResponseEntity.ok(Map.of(
                "token", loginResponse.getToken(),
                "user", loginResponse.getUser()
        ));
    }

    @PostMapping("/forgot-password")
public ResponseEntity<?> forgotPassword(
        @RequestParam String email
) {

    try {

        authService.forgotPassword(
            email
        );

        return ResponseEntity.ok(
            Map.of(
                "message",
                "OTP sent"
            )
        );

    } catch (RuntimeException e) {

        return ResponseEntity
                .badRequest()
                .body(
                    Map.of(
                        "message",
                        e.getMessage()
                    )
                );
    }
}

@PostMapping("/verify-otp")
public ResponseEntity<?> verifyOtp(

        @RequestParam String email,
        @RequestParam String otp

) {

    authService.verifyOtp(
        email,
        otp
    );

    return ResponseEntity.ok(
    Map.of(
        "message",
        "OTP verified"
    )
);
}

@PostMapping("/reset-password")
public ResponseEntity<?> resetPassword(

        @RequestParam String email,

        @RequestParam String otp,

        @RequestParam String newPassword

) {

    authService.resetPassword(
        email,
        otp,
        newPassword
    );

   return ResponseEntity.ok(
    Map.of(
        "message",
        "Password changed"
    )
);
}

    // ✅ REFRESH TOKEN ROTATION — unchanged, correct
    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(
            @CookieValue(name = "refreshToken", required = false) String token,
            HttpServletResponse response
    ) {
        if (token == null) return ResponseEntity.status(401).build();

        RefreshToken rt = refreshRepo.findByToken(token).orElse(null);
        if (rt == null) return ResponseEntity.status(401).body(Map.of("error", "Invalid refresh token"));
        if (rt.getExpiry().isBefore(LocalDateTime.now())) {
            refreshRepo.delete(rt);
            return ResponseEntity.status(401).body(Map.of("error", "Refresh token expired"));
        }

        refreshRepo.delete(rt);

        String newRefresh = jwtUtil.generateRefreshToken();
        RefreshToken newRt = new RefreshToken();
        newRt.setUser(rt.getUser());
        newRt.setToken(newRefresh);
        newRt.setExpiry(LocalDateTime.now().plusDays(7));
        refreshRepo.save(newRt);

        String newAccess = jwtUtil.generateAccessToken(rt.getUser().getEmail(), rt.getUser().getRole().name());

        Cookie cookie = new Cookie("refreshToken", newRefresh);
        cookie.setHttpOnly(true);
        cookie.setSecure(secureCookie);
        cookie.setPath("/auth/refresh");
        cookie.setMaxAge(7 * 24 * 60 * 60);
        response.addCookie(cookie);

        // Refresh only returns new access token — no user object needed
        return ResponseEntity.ok(Map.of("token", newAccess));
    }

    // ✅ LOGOUT — unchanged, correct
    @PostMapping("/logout")
    public ResponseEntity<?> logout(
            @CookieValue(name = "refreshToken", required = false) String token,
            HttpServletResponse response
    ) {
        authService.logoutByRefreshToken(token);

        Cookie cookie = new Cookie("refreshToken", null);
        cookie.setHttpOnly(true);
        cookie.setPath("/auth/refresh");
        cookie.setMaxAge(0);
        response.addCookie(cookie);

        return ResponseEntity.ok("Logged out");
    }
}