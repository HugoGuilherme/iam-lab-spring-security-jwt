package com.hugo.security.jwt.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AccessTestController {

    @GetMapping("/api/user/profile")
    public String userEndpoint(Authentication authentication) {
        return "Área de usuário. Autenticado como: " + authentication.getName();
    }

    @GetMapping("/api/admin/dashboard")
    public String adminEndpoint(Authentication authentication) {
        return "Área administrativa. Autenticado como: " + authentication.getName();
    }
}