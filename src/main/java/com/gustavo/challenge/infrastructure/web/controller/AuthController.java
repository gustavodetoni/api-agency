package com.gustavo.challenge.infrastructure.web.controller;

import com.gustavo.challenge.application.usecase.LoginUseCase;
import com.gustavo.challenge.application.usecase.RefreshTokenUseCase;
import com.gustavo.challenge.application.usecase.RegisterUserUseCase;
import com.gustavo.challenge.infrastructure.web.dto.request.LoginRequest;
import com.gustavo.challenge.infrastructure.web.dto.request.RefreshTokenRequest;
import com.gustavo.challenge.infrastructure.web.dto.request.RegisterRequest;
import com.gustavo.challenge.infrastructure.web.dto.response.AuthResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticação", description = "Operações de autenticação e autorização de usuários")
public class AuthController {

    private final RegisterUserUseCase registerUserUseCase;
    private final LoginUseCase loginUseCase;
    private final RefreshTokenUseCase refreshTokenUseCase;

    @PostMapping("/register")
    @Operation(summary = "Registrar novo usuário", description = "Endpoint para registro de novos usuários no sistema")
    public ResponseEntity<String> register(@RequestBody RegisterRequest request) {
        log.info("Inicio da criação do usuário");
        registerUserUseCase.execute(request);
        log.info("Usuário criado com sucesso");
        return ResponseEntity.ok("Usuário criado com sucesso");
    }

    @PostMapping("/login")
    @Operation(summary = "Realizar login", description = "Autentica o usuário e retorna tokens de acesso (JWT) e refresh para uso nas demais operações da API.")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        log.info("Inicio do login do usuário");
        AuthResponse response = loginUseCase.execute(request);
        log.info("Login do usuário concluído");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renovar token de acesso", description = "Gera um novo token de acesso utilizando o refresh token válido, mantendo a sessão do usuário ativa.")
    public ResponseEntity<AuthResponse> refreshToken(@RequestBody RefreshTokenRequest request) {
        log.info("Inicio do refresh token do usuário");
        AuthResponse response = refreshTokenUseCase.execute(request);
        log.info("Refresh token do usuário concluído");
        return ResponseEntity.ok(response);
    }
}
