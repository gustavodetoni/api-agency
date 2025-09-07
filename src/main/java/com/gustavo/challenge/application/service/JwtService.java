package com.gustavo.challenge.application.service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.gustavo.challenge.domain.model.Role;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.Date;

@Service
public class JwtService {

    @Value("${jwt.secret.access}")
    private String accessSecret;

    @Value("${jwt.secret.refresh}")
    private String refreshSecret;

    @Value("${jwt.expiration.access}")
    private long accessTokenExpiration;

    @Value("${jwt.expiration.refresh}")
    private long refreshTokenExpiration;

    public String generateAccessToken(String email, Role role) {
        Algorithm algorithm = Algorithm.HMAC256(accessSecret);
        return JWT.create()
                .withSubject(email)
                .withClaim("role", role.name())
                .withIssuedAt(new Date(System.currentTimeMillis()))
                .withExpiresAt(new Date(System.currentTimeMillis() + accessTokenExpiration))
                .sign(algorithm);
    }

    public String generateRefreshToken(String email, Role role) {
        Algorithm algorithm = Algorithm.HMAC256(refreshSecret);
        return JWT.create()
                .withSubject(email)
                .withClaim("role", role.name())
                .withIssuedAt(new Date(System.currentTimeMillis()))
                .withExpiresAt(new Date(System.currentTimeMillis() + refreshTokenExpiration))
                .sign(algorithm);
    }

    public Role extractRoleFromAccessToken(String token) {
        DecodedJWT decodedJWT = decodeToken(token, accessSecret);
        if (decodedJWT != null) {
            String roleStr = decodedJWT.getClaim("role").asString();
            return Role.valueOf(roleStr);
        }
        return null;
    }

    public String extractEmailFromAccessToken(String token) {
        DecodedJWT decodedJWT = decodeToken(token, accessSecret);
        return decodedJWT != null ? decodedJWT.getSubject() : null;
    }

    public String extractEmailFromRefreshToken(String token) {
        DecodedJWT decodedJWT = decodeToken(token, refreshSecret);
        return decodedJWT != null ? decodedJWT.getSubject() : null;
    }

    public boolean isAccessTokenValid(String token) {
        return isValid(token, accessSecret);
    }

    public boolean isRefreshTokenValid(String token) {
        return isValid(token, refreshSecret);
    }

    private boolean isValid(String token, String secret) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(secret);
            JWT.require(algorithm).build().verify(token);
            return true;
        } catch (JWTVerificationException e) {
            return false;
        }
    }

    private DecodedJWT decodeToken(String token, String secret) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(secret);
            return JWT.require(algorithm).build().verify(token);
        } catch (JWTVerificationException e) {
            return null;
        }
    }
}