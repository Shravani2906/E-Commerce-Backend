package com.shravani.ecommerce.controller;

import com.shravani.ecommerce.dto.request.LoginRequest;
import com.shravani.ecommerce.dto.request.RegisterRequest;
import com.shravani.ecommerce.dto.response.LoginResponse;
import com.shravani.ecommerce.dto.response.UserResponse;
import com.shravani.ecommerce.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse registerUser(
//        @Valid: Triggers the DTO validations.
            @Valid @RequestBody RegisterRequest request) {
        return userService.registerUser(request);
    }

    @PostMapping("/login")
    public LoginResponse loginUser(
            @Valid @RequestBody LoginRequest request) {
        return userService.loginUser(request);
    }

    @GetMapping("/me")
    public UserResponse getCurrentUser(
            @AuthenticationPrincipal UserDetails userDetails) {

        return userService.getCurrentUser(userDetails.getUsername());
    }
}
