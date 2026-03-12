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
import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.time.LocalDateTime;

@CrossOrigin(
    origins = "http://localhost:5173",
    allowCredentials= "true",
    allowedHeaders = "*",
    methods = { RequestMethod.GET, RequestMethod.POST, RequestMethod.OPTIONS }
)

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final RefreshTokenRepository refreshRepo;
    private final JwtUtil jwtUtil;

    @Value("${app.security.cookie.secure:false}")
    private boolean secureCookie;

    public AuthController(
            AuthService authService,
            RefreshTokenRepository refreshRepo,
            JwtUtil jwtUtil
    ) {
        this.authService = authService;
        this.refreshRepo = refreshRepo;
        this.jwtUtil = jwtUtil;
    }
    
    @PostMapping("/register")
    public ResponseEntity<?> register(
        @Valid @RequestBody RegisterRequest request
        ) {
                // SECURITY: Prevent public registration of Admins
                if (request.getRole() == Role.ADMIN) {
                    return ResponseEntity.status(403).body(java.util.Map.of("error", "Admin registration is restricted."));
                }

                authService.register(
                        request.getName(),
                        request.getEmail(),
                        request.getPassword(),
                        request.getRole()
                        );
                        return ResponseEntity.status(201).body(java.util.Map.of("message", "User registered"));
                }




    // LOGIN
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody LoginRequest request,
            HttpServletResponse response
    ) {
        try{
        LoginResponse tokens =
                authService.login(
                        request.getEmail(),
                        request.getPassword()
                );

        Cookie cookie = new Cookie("refreshToken", tokens.getRefreshToken());
        cookie.setHttpOnly(true);
        cookie.setSecure(secureCookie); // Configurable for prod
        cookie.setPath("/auth/refresh");
        cookie.setMaxAge(7 * 24 * 60 * 60);

        response.addCookie(cookie);

        return ResponseEntity.ok(
                new LoginResponse(tokens.getAccessToken(), null)
        );
        }
catch (RuntimeException ex) {

        // THIS is the key fix
        return ResponseEntity
                .status(401)
                .body(java.util.Map.of("error", "Invalid email or password"));
    }
    }

    // REFRESH (ROTATION)
    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(
            @CookieValue(name = "refreshToken", required = false) String token,
            HttpServletResponse response
    ) {
        if (token == null) return ResponseEntity.status(401).build();

        RefreshToken rt = refreshRepo.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        if (rt.getExpiry().isBefore(LocalDateTime.now())) {
            refreshRepo.delete(rt);
            return ResponseEntity.status(401).build();
        }

        // ROTATE
        refreshRepo.delete(rt);

        String newRefresh = jwtUtil.generateRefreshToken();
        RefreshToken newRt = new RefreshToken();
        newRt.setUser(rt.getUser());
        newRt.setToken(newRefresh);
        newRt.setExpiry(LocalDateTime.now().plusDays(7));
        refreshRepo.save(newRt);

        String newAccess =
                jwtUtil.generateAccessToken(
                        rt.getUser().getEmail(),
                        rt.getUser().getRole().name()
                );

        Cookie cookie = new Cookie("refreshToken", newRefresh);
        cookie.setHttpOnly(true);
        cookie.setSecure(secureCookie);
        cookie.setPath("/auth/refresh");
        cookie.setMaxAge(7 * 24 * 60 * 60);

        response.addCookie(cookie);

        return ResponseEntity.ok(new LoginResponse(newAccess, null));
    }

    // LOGOUT (NO 403 EVER)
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
