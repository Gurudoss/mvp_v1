package com.trustanddonate.backend.mvp_v1.config;

import com.trustanddonate.backend.mvp_v1.model.Role;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initAdmin(UserRepository userRepo, PasswordEncoder passwordEncoder) {
        return args -> {
            // Check if the default admin already exists to avoid duplicates
            if (userRepo.findByEmail("admin@trustanddonate.com").isEmpty()) {
                User admin = new User();
                admin.setName("System Admin");
                admin.setEmail("admin@trustanddonate.com");
                // SECURITY NOTE: Change this password immediately after first login or use an env var
                admin.setPassword(passwordEncoder.encode("admin123")); 
                admin.setRole(Role.ADMIN);
                
                userRepo.save(admin);
                System.out.println(">>> SECURITY: Default Admin Created (admin@trustanddonate.com / admin123)");
            }
        };
    }
}
