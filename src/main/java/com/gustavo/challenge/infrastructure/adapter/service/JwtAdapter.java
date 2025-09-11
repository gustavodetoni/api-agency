package com.gustavo.challenge.infrastructure.adapter.service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.gustavo.challenge.application.port.shared.TokenGeneratorPort;
import com.gustavo.challenge.domain.model.Role;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@Slf4j
public class JwtAdapter implements TokenGeneratorPort {

    @Value("${jwt.secret.access}")
    private String accessSecret;

    @Value("${jwt.secret.refresh}")
    private String refreshSecret;

    @Value("${jwt.expiration.access}")
    private long accessTokenExpiration;

    @Value("${jwt.expiration.refresh}")
    private long refreshTokenExpiration;

    @Override
    public String generateAccessToken(String email, Role role) {
        try {
            return JWT.create()
                    .withSubject(email)
                    .withClaim("role", role.name())
                    .withExpiresAt(new Date(System.currentTimeMillis() + accessTokenExpiration))
                    .sign(Algorithm.HMAC256(accessSecret));
        } catch (Exception error) {
            log.error("Falha ao gerar Access Token para usuário {} com role {}: {}",
                    email, role, error.getMessage(), error);
            return null;
        }
    }

    @Override
    public String generateRefreshToken(String email, Role role) {
        try {
            return JWT.create()
                    .withSubject(email)
                    .withClaim("role", role.name())
                    .withExpiresAt(new Date(System.currentTimeMillis() + refreshTokenExpiration))
                    .sign(Algorithm.HMAC256(refreshSecret));
        } catch (Exception error) {
            log.error("Falha ao gerar Refresh Token para usuário {} com role {}: {}",
                    email, role, error.getMessage(), error);
            return null;
        }
    }

    @Override
    public boolean isAccessTokenValid(String token) {
        return isValid(token, accessSecret);
    }

    @Override
    public boolean isRefreshTokenValid(String token) {
        return isValid(token, refreshSecret);
    }

    @Override
    public String extractEmailFromAccessToken(String token) {
        DecodedJWT decodedJWT = decodeToken(token, accessSecret);
        if (decodedJWT == null) {
            return null;
        }
        return decodedJWT.getSubject();
    }

    @Override
    public String extractEmailFromRefreshToken(String token) {
        DecodedJWT decodedJWT = decodeToken(token, refreshSecret);
        if (decodedJWT == null) {
            return null;
        }
        return decodedJWT.getSubject();
    }

    @Override
    public Role extractRoleFromAccessToken(String token) {
        DecodedJWT decodedJWT = decodeToken(token, accessSecret);
        if (decodedJWT != null) {
            String roleStr = decodedJWT.getClaim("role").asString();
            return Role.valueOf(roleStr);
        }
        return null;
    }

    private boolean isValid(String token, String secret) {
        try {
            JWT.require(Algorithm.HMAC256(secret)).build().verify(token);
            return true;
        } catch (JWTVerificationException error) {
            log.error("Token inválido: {}", error.getMessage());
            return false;
        }
    }

    private DecodedJWT decodeToken(String token, String secret) {
        try {
            return JWT.require(Algorithm.HMAC256(secret)).build().verify(token);
        } catch (JWTVerificationException error) {
            log.error("Token inválido: {}", error.getMessage());
            return null;
        }
    }
}