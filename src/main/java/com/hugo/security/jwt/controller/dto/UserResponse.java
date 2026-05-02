package com.hugo.security.jwt.controller.dto;

import com.hugo.security.jwt.model.UserRole;

public class UserResponse {

    private Long id;
    private String username;
    private UserRole role;

    public UserResponse(Long id, String username, UserRole role) {
        this.id = id;
        this.username = username;
        this.role = role;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public UserRole getRole() {
        return role;
    }
}
