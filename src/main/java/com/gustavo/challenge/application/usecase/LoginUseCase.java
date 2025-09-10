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

        User user = getUserByEmail(request.getEmail());
        AuthResponse response = generateAuthResponse(user);

        log.info("Login realizado com sucesso para usuário: {}", user.getEmail());
        return response;
    }

    private User getUserByEmail(String email) {
        return userRepositoryPort.findByEmail(email)
                .orElseThrow(() -> new NotFoundException(email));
    }

    private AuthResponse generateAuthResponse(User user) {
        var accessToken = tokenGeneratorPort.generateAccessToken(user.getEmail(), user.getRole());
        var refreshToken = tokenGeneratorPort.generateRefreshToken(user.getEmail(), user.getRole());
        return new AuthResponse(accessToken, refreshToken);
    }
}