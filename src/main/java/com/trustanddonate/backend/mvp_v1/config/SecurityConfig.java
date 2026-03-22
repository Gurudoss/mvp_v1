package com.trustanddonate.backend.mvp_v1.config;

import com.trustanddonate.backend.mvp_v1.security.JwtAuthFilter;

import org.springframework.beans.factory.annotation.Value;

import com.trustanddonate.backend.mvp_v1.security.ApiAuthErrorHandler;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.http.HttpMethod;
import org.springframework.boot.web.servlet.MultipartConfigFactory;
import jakarta.servlet.MultipartConfigElement;
import org.springframework.util.unit.DataSize;



import java.util.Arrays;
import java.util.List;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    // CORS Allowed Origins - Configurable via environment variable
    // Use comma-separated values for multiple origins (e.g., "http://localhost:5173,https://example.com")
    @Value("${cors.allowed-origins:http://localhost:5173}")
    private String corsAllowedOrigins;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http

            // 🌍 CORS (required for cookies / frontend)
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            // ❌ No CSRF for stateless JWT APIs
            .csrf(csrf -> csrf.disable())

            // 🔒 Stateless session
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )


            // AUTHORIZATION RULES

            // 🛡️ DAY 31 — SECURITY HEADERS
            .headers(headers -> headers
                .contentTypeOptions(withDefaults())
                .frameOptions(frame -> frame.deny())
            )

            // 🔐 AUTH ERROR HANDLING (DAY 33 FIX)
            .exceptionHandling(ex -> ex

                // ❌ NO TOKEN / INVALID TOKEN → 401
                .authenticationEntryPoint((request, response, authException) -> {
                    ApiAuthErrorHandler.write(
                        response,
                        HttpServletResponse.SC_UNAUTHORIZED,
                        "UNAUTHORIZED",
                        "Authentication required"
                    );
                })

                // ⛔ TOKEN OK BUT WRONG ROLE → 403
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    ApiAuthErrorHandler.write(
                        response,
                        HttpServletResponse.SC_FORBIDDEN,
                        "FORBIDDEN",
                        "Access denied"
                    );
                })
            )

            // 🔐 ROUTE SECURITY

            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll() // For H2 Console access
                .requestMatchers("/auth/**").permitAll()

                // STEP 1: Allow public access to view requests and make donations
                .requestMatchers("/public/**").permitAll()
                // 🔒 SECURITY: File access is now handled by SecureFileController, which has its own authorization.
                // Removing permitAll() here ensures requests to /files/** fall through to anyRequest().authenticated().
                .anyRequest().authenticated()
            )

            // 🔑 JWT FILTER
            .addFilterBefore(
                jwtAuthFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }

    // 🔑 PASSWORD HASHING
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }


    // AUTH MANAGER
    // 🔐 AUTH MANAGER
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config
    ) throws Exception {
        return config.getAuthenticationManager();
    }


    // 🌍 CORS CONFIG (SAFE & REQUIRED)
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        // Parse allowed origins from environment variable (comma-separated)
        List<String> allowedOrigins = Arrays.stream(corsAllowedOrigins.split(","))
                .map(String::trim)
                .toList();
        config.setAllowedOrigins(allowedOrigins);

        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Cache-Control", "Content-Type", "Cookie", "Idempotency-Key", "X-Requested-With"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
public MultipartConfigElement multipartConfigElement() {
    MultipartConfigFactory factory = new MultipartConfigFactory();
    factory.setMaxFileSize(DataSize.ofMegabytes(20));
    factory.setMaxRequestSize(DataSize.ofMegabytes(20));
    return factory.createMultipartConfig();
}

}
