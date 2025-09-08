package com.gustavo.challenge.application.service;

import com.gustavo.challenge.domain.model.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.*;

@DisplayName("JwtService Unit Tests")
class JwtServiceTest {

    private JwtService jwtService;
    private final String testAccessSecret = "test-access-secret-key-for-testing";
    private final String testRefreshSecret = "test-refresh-secret-key-for-testing";
    private final long accessTokenExpiration = 3600000L; // 1 hour
    private final long refreshTokenExpiration = 7200000L; // 2 hours

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "accessSecret", testAccessSecret);
        ReflectionTestUtils.setField(jwtService, "refreshSecret", testRefreshSecret);
        ReflectionTestUtils.setField(jwtService, "accessTokenExpiration", accessTokenExpiration);
        ReflectionTestUtils.setField(jwtService, "refreshTokenExpiration", refreshTokenExpiration);
    }

    @Nested
    @DisplayName("Access Token Tests")
    class AccessTokenTests {

        @Test
        @DisplayName("Should generate valid access token")
        void shouldGenerateValidAccessToken() {
            String email = "test@example.com";
            Role role = Role.USER;

            String token = jwtService.generateAccessToken(email, role);

            assertThat(token).isNotNull().isNotEmpty();
            assertThat(jwtService.isAccessTokenValid(token)).isTrue();
            assertThat(jwtService.extractEmailFromAccessToken(token)).isEqualTo(email);
        }

        @Test
        @DisplayName("Should validate access token correctly")
        void shouldValidateAccessTokenCorrectly() {
            String email = "test@example.com";
            Role role = Role.ADMIN;
            String token = jwtService.generateAccessToken(email, role);

            assertThat(jwtService.isAccessTokenValid(token)).isTrue();
            assertThat(jwtService.isAccessTokenValid("invalid-token")).isFalse();
            assertThat(jwtService.isAccessTokenValid(null)).isFalse();
            assertThat(jwtService.isAccessTokenValid("")).isFalse();
        }

        @Test
        @DisplayName("Should extract email from access token")
        void shouldExtractEmailFromAccessToken() {
            String email = "user@example.com";
            Role role = Role.USER;
            String token = jwtService.generateAccessToken(email, role);

            String extractedEmail = jwtService.extractEmailFromAccessToken(token);

            assertThat(extractedEmail).isEqualTo(email);
        }

        @Test
        @DisplayName("Should return null when extracting email from invalid access token")
        void shouldReturnNullWhenExtractingEmailFromInvalidAccessToken() {
            assertThat(jwtService.extractEmailFromAccessToken("invalid-token")).isNull();
            assertThat(jwtService.extractEmailFromAccessToken(null)).isNull();
            assertThat(jwtService.extractEmailFromAccessToken("")).isNull();
        }
    }

    @Nested
    @DisplayName("Refresh Token Tests")
    class RefreshTokenTests {

        @Test
        @DisplayName("Should generate valid refresh token")
        void shouldGenerateValidRefreshToken() {
            String email = "test@example.com";
            Role role = Role.USER;

            String token = jwtService.generateRefreshToken(email, role);

            assertThat(token).isNotNull().isNotEmpty();
            assertThat(jwtService.isRefreshTokenValid(token)).isTrue();
            assertThat(jwtService.extractEmailFromRefreshToken(token)).isEqualTo(email);
        }

        @Test
        @DisplayName("Should validate refresh token correctly")
        void shouldValidateRefreshTokenCorrectly() {
            String email = "test@example.com";
            Role role = Role.ADMIN;
            String token = jwtService.generateRefreshToken(email, role);

            assertThat(jwtService.isRefreshTokenValid(token)).isTrue();
            assertThat(jwtService.isRefreshTokenValid("invalid-token")).isFalse();
            assertThat(jwtService.isRefreshTokenValid(null)).isFalse();
            assertThat(jwtService.isRefreshTokenValid("")).isFalse();
        }

        @Test
        @DisplayName("Should extract email from refresh token")
        void shouldExtractEmailFromRefreshToken() {
            String email = "user@example.com";
            Role role = Role.USER;
            String token = jwtService.generateRefreshToken(email, role);

            String extractedEmail = jwtService.extractEmailFromRefreshToken(token);

            assertThat(extractedEmail).isEqualTo(email);
        }

        @Test
        @DisplayName("Should return null when extracting email from invalid refresh token")
        void shouldReturnNullWhenExtractingEmailFromInvalidRefreshToken() {
            assertThat(jwtService.extractEmailFromRefreshToken("invalid-token")).isNull();
            assertThat(jwtService.extractEmailFromRefreshToken(null)).isNull();
            assertThat(jwtService.extractEmailFromRefreshToken("")).isNull();
        }
    }

    @Nested
    @DisplayName("Token Isolation Tests")
    class TokenIsolationTests {

        @Test
        @DisplayName("Access token should not be valid as refresh token")
        void accessTokenShouldNotBeValidAsRefreshToken() {
            String email = "test@example.com";
            Role role = Role.USER;
            String accessToken = jwtService.generateAccessToken(email, role);

            assertThat(jwtService.isAccessTokenValid(accessToken)).isTrue();
            assertThat(jwtService.isRefreshTokenValid(accessToken)).isFalse();
        }

        @Test
        @DisplayName("Refresh token should not be valid as access token")
        void refreshTokenShouldNotBeValidAsAccessToken() {
            String email = "test@example.com";
            Role role = Role.USER;
            String refreshToken = jwtService.generateRefreshToken(email, role);

            assertThat(jwtService.isRefreshTokenValid(refreshToken)).isTrue();
            assertThat(jwtService.isAccessTokenValid(refreshToken)).isFalse();
        }
    }
}