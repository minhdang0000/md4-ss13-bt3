package com.example.identityservice.controller;

import com.example.identityservice.model.dto.RegisterRequest;
import com.example.identityservice.model.dto.TokenResponse;
import com.example.identityservice.model.dto.UserResponse;
import com.example.identityservice.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@RequestBody RegisterRequest request) {
        UserResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/test-token")
    public ResponseEntity<TokenResponse> testToken(@RequestParam String username) {
        TokenResponse response = authService.generateTestToken(username);
        return ResponseEntity.ok(response);
    }
}
