package com.gustavo.challenge.application.usecase;

import org.springframework.stereotype.Component;

import com.gustavo.challenge.application.port.out.UserRepositoryPort;
import com.gustavo.challenge.application.port.shared.TokenGeneratorPort;
import com.gustavo.challenge.application.shared.UseCase;
import com.gustavo.challenge.domain.exception.InvalidTokenException;
import com.gustavo.challenge.domain.exception.NotFoundException;
import com.gustavo.challenge.domain.model.User;
import com.gustavo.challenge.infrastructure.web.dto.request.RefreshTokenRequest;
import com.gustavo.challenge.infrastructure.web.dto.response.AuthResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class RefreshTokenUseCase implements UseCase<RefreshTokenRequest, AuthResponse> {

    private final UserRepositoryPort userRepositoryPort;
    private final TokenGeneratorPort tokenGeneratorPort;

    @Override
    public AuthResponse execute(RefreshTokenRequest request) {
        log.info("Tentativa de refresh token");

        if (!tokenGeneratorPort.isRefreshTokenValid(request.getRefreshToken())) {
            log.warn("Refresh token inválido fornecido");
            throw new InvalidTokenException("Invalid Refresh Token");
        }

        String email = tokenGeneratorPort.extractEmailFromRefreshToken(request.getRefreshToken());

        User user = userRepositoryPort.findByEmail(email).orElse(null);
        if (user == null) {
            log.warn("Nenhum usuário encontrado com o email: {}", email);
            throw new NotFoundException(email);
        }

        String newAccessToken = tokenGeneratorPort.generateAccessToken(user.getEmail(), user.getRole());

        String newRefreshToken = tokenGeneratorPort.generateRefreshToken(user.getEmail(), user.getRole());

        AuthResponse response = new AuthResponse(newAccessToken, newRefreshToken);

        log.info("Novos tokens gerados para usuário: {}", user.getEmail());

        return response;
    }
}