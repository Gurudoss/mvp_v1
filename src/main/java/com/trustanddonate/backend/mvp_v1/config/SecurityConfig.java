package com.trustanddonate.backend.mvp_v1.config;

import com.trustanddonate.backend.mvp_v1.security.JwtAuthFilter;
<<<<<<< HEAD
import org.springframework.beans.factory.annotation.Value;
=======
import com.trustanddonate.backend.mvp_v1.security.ApiAuthErrorHandler;
import jakarta.servlet.http.HttpServletResponse;
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005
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
<<<<<<< HEAD
            // ENABLE CORS (SECURITY LEVEL)
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            // DISABLE CSRF (JWT + API)
            .csrf(csrf -> csrf.disable())

            // STATELESS JWT
=======
            // 🌍 CORS (required for cookies / frontend)
            .cors(withDefaults())

            // ❌ No CSRF for stateless JWT APIs
            .csrf(csrf -> csrf.disable())

            // 🔒 Stateless session
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

<<<<<<< HEAD
            // AUTHORIZATION RULES
=======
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
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll() // For H2 Console access
                .requestMatchers("/auth/**").permitAll()
<<<<<<< HEAD
                // STEP 1: Allow public access to view requests and make donations
                .requestMatchers("/public/**").permitAll()
                .requestMatchers("/files/**").permitAll()
                .anyRequest().authenticated()
            )

            // JWT FILTER
=======
                .anyRequest().authenticated()
            )

            // 🔑 JWT FILTER
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005
            .addFilterBefore(
                jwtAuthFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }

<<<<<<< HEAD
    // PASSWORD ENCODER
=======
    // 🔑 PASSWORD HASHING
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

<<<<<<< HEAD
    // AUTH MANAGER
=======
    // 🔐 AUTH MANAGER
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config
    ) throws Exception {
        return config.getAuthenticationManager();
    }

<<<<<<< HEAD
    // CORS CONFIG (THIS IS CRITICAL)
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        // Parse allowed origins from environment variable (comma-separated)
        List<String> allowedOrigins = Arrays.stream(corsAllowedOrigins.split(","))
                .map(String::trim)
                .toList();
        config.setAllowedOrigins(allowedOrigins);
        
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
=======
    // 🌍 CORS CONFIG (SAFE & REQUIRED)
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:5173"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005
        config.setAllowedHeaders(List.of("*"));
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
