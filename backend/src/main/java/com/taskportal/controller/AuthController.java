package com.taskportal.controller;

import com.taskportal.dto.Dto;
import com.taskportal.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "Register a new user")
    public ResponseEntity<Dto.ApiResponse<Dto.AuthResponse>> register(
            @Valid @RequestBody Dto.RegisterRequest request) {
        Dto.AuthResponse response = authService.register(request);
        return ResponseEntity.ok(Dto.ApiResponse.success(response, "Registered successfully"));
    }

    @PostMapping("/login")
    @Operation(summary = "Login and get JWT token")
    public ResponseEntity<Dto.ApiResponse<Dto.AuthResponse>> login(
            @Valid @RequestBody Dto.LoginRequest request) {
        Dto.AuthResponse response = authService.login(request);
        return ResponseEntity.ok(Dto.ApiResponse.success(response, "Login successful"));
    }
}
