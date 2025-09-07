package com.gustavo.challenge.infrastructure.controller;

import com.gustavo.challenge.application.service.AuthService;
import com.gustavo.challenge.infrastructure.dto.AuthResponse;
import com.gustavo.challenge.infrastructure.dto.LoginRequest;
import com.gustavo.challenge.infrastructure.dto.RefreshTokenRequest;
import com.gustavo.challenge.infrastructure.dto.RegisterRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegisterRequest request) {
        log.info("Inicio da criação do usuário::AuthController");
        authService.register(request);
        log.info("Usuário criado com sucesso::AuthController");
        return ResponseEntity.ok("User registered successfully!");
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        log.info("Inicio do login do usuário::AuthController");
        AuthResponse response = authService.login(request);
        log.info("Login do usuário concluído::AuthController");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refreshToken(@RequestBody RefreshTokenRequest request) {
        log.info("Inicio do refresh token do usuário::AuthController");
        String newAccessToken = authService.refreshToken(request.getRefreshToken());
        AuthResponse response = new AuthResponse(newAccessToken, request.getRefreshToken());
        log.info("Refresh token do usuário concluído::AuthController");
        return ResponseEntity.ok(response);
    }
}
