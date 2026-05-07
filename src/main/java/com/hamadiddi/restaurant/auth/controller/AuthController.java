package com.hamadiddi.restaurant.auth.controller;

import com.hamadiddi.restaurant.auth.dto.AuthResponse;
import com.hamadiddi.restaurant.auth.dto.LoginRequest;
import com.hamadiddi.restaurant.auth.dto.RegisterRequest;
import com.hamadiddi.restaurant.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
