package com.inmobiliaria.real_estate_system.controller;

import com.inmobiliaria.real_estate_system.dto.common.ApiResponse;
import com.inmobiliaria.real_estate_system.dto.request.UserLoginRequest;
import com.inmobiliaria.real_estate_system.dto.request.UserRegisterRequest;
import com.inmobiliaria.real_estate_system.dto.response.AuthResponse;
import com.inmobiliaria.real_estate_system.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody UserLoginRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(authService.login(request)));
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody UserRegisterRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(authService.register(request)));
    }
}