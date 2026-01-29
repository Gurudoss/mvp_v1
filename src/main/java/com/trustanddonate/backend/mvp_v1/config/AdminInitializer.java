package com.trustanddonate.backend.mvp_v1.config;

import com.trustanddonate.backend.mvp_v1.model.Role;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminInitializer {

    @Bean
    CommandLineRunner createAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            if (!userRepository.existsByEmail("admin@trust.com")) {

                User admin = new User();
                admin.setName("Admin");
                admin.setEmail("admin@trust.com");
                admin.setPassword(passwordEncoder.encode("Admin@123")); //  BCrypt
                admin.setRole(Role.ADMIN);

                userRepository.save(admin);

                System.out.println("Admin created");
            }
        };
    }
}
