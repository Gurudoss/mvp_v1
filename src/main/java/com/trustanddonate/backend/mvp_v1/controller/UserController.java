package com.trustanddonate.backend.mvp_v1.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
@PreAuthorize("isAuthenticated()") // 🔒 SECURE: Ensure only authenticated users can access
public class UserController {

    @GetMapping("/dashboard")
    public String userDashboard() {
        return "USER dashboard accessed";
    }
}
