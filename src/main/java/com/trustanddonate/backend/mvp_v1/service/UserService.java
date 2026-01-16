package com.trustanddonate.backend.mvp_v1.service;

import com.trustanddonate.backend.mvp_v1.dto.RegisterRequest;
import com.trustanddonate.backend.mvp_v1.model.Role;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.exception.EmailAlreadyExistsException;
import com.trustanddonate.backend.mvp_v1.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User register(RegisterRequest req) {

        if (userRepository.existsByEmail(req.email)) {
            throw new EmailAlreadyExistsException("Email already registered");
        }

        // ✅ Default role
        Role role = (req.role == null) ? Role.STUDENT : req.role;

        // ❌ Block ADMIN self-register
        if (role == Role.ADMIN) {
            throw new RuntimeException("ADMIN cannot be self-registered");
        }

        User user = new User();
        user.setName(req.name);
        user.setEmail(req.email);
        user.setPassword(passwordEncoder.encode(req.password));
        user.setRole(role);

        return userRepository.save(user);
    }
}
