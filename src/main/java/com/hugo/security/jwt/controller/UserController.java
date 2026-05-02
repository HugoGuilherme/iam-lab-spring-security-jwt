package com.hugo.security.jwt.controller;

import com.hugo.security.jwt.controller.dto.CreateUserRequest;
import com.hugo.security.jwt.controller.dto.UserResponse;
import com.hugo.security.jwt.model.User;
import com.hugo.security.jwt.service.UserService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@RequestBody @Valid CreateUserRequest request) {
        User user = service.save(request);

        logger.info("AUDIT user_created username={} role={}", user.getUsername(), user.getRole());

        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getRole()
        );
    }
}
