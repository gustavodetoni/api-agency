package com.gustavo.challenge.application.port.shared;

import com.gustavo.challenge.domain.model.Role;

public interface TokenGeneratorPort {
    String generateAccessToken(String email, Role role);

    String generateRefreshToken(String email, Role role);

    boolean isAccessTokenValid(String token);

    boolean isRefreshTokenValid(String token);

    String extractEmailFromAccessToken(String token);

    String extractEmailFromRefreshToken(String token);

    Role extractRoleFromAccessToken(String token);
}