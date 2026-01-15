package com.trustanddonate.backend.mvp_v1.dto;
import com.trustanddonate.backend.mvp_v1.model.Role;

public class RegisterRequest {

    public String name;
    public String email;
    public String password;
    public Role role;

    public RegisterRequest() {} // REQUIRED
}
