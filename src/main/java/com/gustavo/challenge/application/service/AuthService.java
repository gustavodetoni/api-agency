package com.gustavo.challenge.application.service;

import com.gustavo.challenge.domain.model.Role;
import com.gustavo.challenge.domain.model.User;
import com.gustavo.challenge.domain.repository.UserRepository;
import com.gustavo.challenge.infrastructure.dto.AuthResponse;
import com.gustavo.challenge.infrastructure.dto.LoginRequest;
import com.gustavo.challenge.infrastructure.dto.RegisterRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public void register(RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists.");
        }
        var user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.USER)
                .build();
        userRepository.save(user);
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        var user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));
        var accessToken = jwtService.generateAccessToken(user.getEmail(), user.getRole());
        var refreshToken = jwtService.generateRefreshToken(user.getEmail(), user.getRole());
        var response = new AuthResponse(accessToken, refreshToken);
        return response;
    }

    public String refreshToken(String token) {
        if (jwtService.isRefreshTokenValid(token)) {
            String email = jwtService.extractEmailFromRefreshToken(token);
            var user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            return jwtService.generateAccessToken(email, user.getRole());
        }
        throw new RuntimeException("Invalid or expired refresh token");
    }
}