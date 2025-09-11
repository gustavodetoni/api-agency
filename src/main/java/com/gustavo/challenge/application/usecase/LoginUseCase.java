package com.gustavo.challenge.application.usecase;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Component;

import com.gustavo.challenge.application.port.out.UserRepositoryPort;
import com.gustavo.challenge.application.port.shared.TokenGeneratorPort;
import com.gustavo.challenge.application.shared.UseCase;
import com.gustavo.challenge.domain.exception.NotFoundException;
import com.gustavo.challenge.domain.model.User;
import com.gustavo.challenge.infrastructure.web.dto.request.LoginRequest;
import com.gustavo.challenge.infrastructure.web.dto.response.AuthResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class LoginUseCase implements UseCase<LoginRequest, AuthResponse> {

    private final UserRepositoryPort userRepositoryPort;
    private final TokenGeneratorPort tokenGeneratorPort;
    private final AuthenticationManager authenticationManager;

    @Override
    public AuthResponse execute(LoginRequest request) {
        log.info("Tentativa de login para usuário: {}", request.getEmail());

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        User user = userRepositoryPort.findByEmail(request.getEmail()).orElse(null);
        if (user == null) {
            log.warn("Nenhum usuário encontrado com o email: {}", request.getEmail());
            throw new NotFoundException(request.getEmail());
        }

        String accessToken = tokenGeneratorPort.generateAccessToken(user.getEmail(), user.getRole());

        String refreshToken = tokenGeneratorPort.generateRefreshToken(user.getEmail(), user.getRole());

        AuthResponse response = new AuthResponse(accessToken, refreshToken);

        log.info("Login realizado com sucesso para usuário: {}", user.getEmail());

        return response;
    }
}