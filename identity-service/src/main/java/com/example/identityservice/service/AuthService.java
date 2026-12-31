package com.example.identityservice.service;

import com.example.identityservice.model.dto.LoginRequest;
import com.example.identityservice.model.dto.RegisterRequest;
import com.example.identityservice.model.dto.TokenResponse;
import com.example.identityservice.model.dto.UserResponse;
import com.example.identityservice.model.entity.User;
import com.example.identityservice.repository.UserRepository;
import com.example.identityservice.security.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }

        String assignedRole;
        if (request.getRole() == null || request.getRole().isBlank()) {
            assignedRole = "ROLE_USER";
        } else {
            assignedRole = request.getRole().trim();
        }

        String hashedPassword = passwordEncoder.encode(request.getPassword());

        User user = User.builder()
                .username(request.getUsername().trim())
                .password(hashedPassword)
                .role(assignedRole)
                .build();

        User savedUser = userRepository.save(user);
        log.info("Registered user with id={}", savedUser.getId());

        return UserResponse.builder()
                .id(savedUser.getId())
                .username(savedUser.getUsername())
                .role(savedUser.getRole())
                .build();
    }

    @Transactional(readOnly = true)
    public TokenResponse generateTestToken(String username) {
        User user = userRepository.findByUsername(username.trim())
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));

        String token = jwtUtil.generateToken(user);
        return TokenResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .build();
    }

    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest request) {
        if (request.getUsername() == null || request.getPassword() == null) {
            throw new BadCredentialsException("Bad credentials");
        }

        User user = userRepository.findByUsername(request.getUsername().trim())
                .orElseThrow(() -> new BadCredentialsException("Bad credentials"));

        boolean isPasswordValid = passwordEncoder.matches(request.getPassword(), user.getPassword());
        if (!isPasswordValid) {
            throw new BadCredentialsException("Bad credentials");
        }

        String token = jwtUtil.generateToken(user);
        return TokenResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .build();
    }


}
