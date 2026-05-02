package com.hugo.security.jwt.controller;

import java.time.Instant;

import com.hugo.security.jwt.controller.dto.LoginRequest;
import com.hugo.security.jwt.controller.dto.LoginResponse;
import com.hugo.security.jwt.model.User;
import com.hugo.security.jwt.security.JwtService;
import com.hugo.security.jwt.service.UserService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    private final UserService userService;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(
            UserService userService,
            BCryptPasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody @Valid LoginRequest request) {
        User user = userService.findByUsername(request.getUsername());

        if (user == null) {
            logger.warn("AUDIT login_failed username={} reason=user_not_found", request.getUsername());
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário ou senha inválidos");
        }

        boolean passwordMatches = passwordEncoder.matches(
                request.getPassword(),
                user.getPassword()
        );

        if (!passwordMatches) {
            logger.warn("AUDIT login_failed username={} reason=invalid_password", request.getUsername());
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário ou senha inválidos");
        }

        Instant issuedAt = Instant.now();
        Instant expiresAt = jwtService.calculateExpiration(issuedAt);
        String token = jwtService.generateToken(user.getUsername(), user.getRole().name(), issuedAt);

        logger.info("AUDIT login_success username={} role={}", user.getUsername(), user.getRole());

        return new LoginResponse(
                token,
                "Bearer",
                jwtService.getExpirationInSeconds(),
                expiresAt
        );
    }
}
