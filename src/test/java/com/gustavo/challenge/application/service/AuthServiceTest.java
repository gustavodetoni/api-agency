package com.gustavo.challenge.application.service;

import com.gustavo.challenge.domain.exception.AlreadyExistsException;
import com.gustavo.challenge.domain.exception.InvalidTokenException;
import com.gustavo.challenge.domain.exception.NotFoundException;
import com.gustavo.challenge.domain.model.User;
import com.gustavo.challenge.domain.repository.UserRepository;
import com.gustavo.challenge.factory.TestDataFactory;
import com.gustavo.challenge.infrastructure.web.dto.request.LoginRequest;
import com.gustavo.challenge.infrastructure.web.dto.request.RegisterRequest;
import com.gustavo.challenge.infrastructure.web.dto.response.AuthResponse;
import com.gustavo.challenge.infrastructure.web.mapper.UserMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService Unit Tests")
class AuthServiceTest {

        @Mock
        private UserRepository userRepository;

        @Mock
        private PasswordEncoder passwordEncoder;

        @Mock
        private JwtService jwtService;

        @Mock
        private AuthenticationManager authenticationManager;

        @Mock
        private UserMapper userMapper;

        @InjectMocks
        private AuthService authService;

        private RegisterRequest registerRequest;
        private LoginRequest loginRequest;
        private User user;

        @BeforeEach
        void setUp() {
                registerRequest = TestDataFactory.createValidRegisterRequest();
                loginRequest = TestDataFactory.createValidLoginRequest();
                user = TestDataFactory.createValidUser();
        }

        @Nested
        @DisplayName("Register Tests")
        class RegisterTests {

                @Test
                @DisplayName("Should register user successfully when email is not taken")
                void shouldRegisterUserSuccessfully() {
                        when(userRepository.findByEmail(registerRequest.getEmail()))
                                        .thenReturn(Optional.empty());
                        when(passwordEncoder.encode(registerRequest.getPassword()))
                                        .thenReturn("encoded-password");
                        when(userMapper.toEntity(eq(registerRequest), anyString()))
                                        .thenReturn(user);
                        when(userRepository.save(user))
                                        .thenReturn(user);

                        assertThatCode(() -> authService.register(registerRequest))
                                        .doesNotThrowAnyException();

                        verify(userRepository).findByEmail(registerRequest.getEmail());
                        verify(passwordEncoder).encode(registerRequest.getPassword());
                        verify(userMapper).toEntity(registerRequest, "encoded-password");
                        verify(userRepository).save(user);
                }

                @Test
                @DisplayName("Should throw AlreadyExistsException when email is already taken")
                void shouldThrowAlreadyExistsExceptionWhenEmailTaken() {
                        when(userRepository.findByEmail(registerRequest.getEmail()))
                                        .thenReturn(Optional.of(user));

                        assertThatThrownBy(() -> authService.register(registerRequest))
                                        .isInstanceOf(AlreadyExistsException.class)
                                        .hasMessage(registerRequest.getEmail());

                        verify(userRepository).findByEmail(registerRequest.getEmail());
                        verify(passwordEncoder, never()).encode(anyString());
                        verify(userRepository, never()).save(any());
                }
        }

        @Nested
        @DisplayName("Login Tests")
        class LoginTests {

                @Test
                @DisplayName("Should login successfully with valid credentials")
                void shouldLoginSuccessfully() {
                        String accessToken = "access-token";
                        String refreshToken = "refresh-token";

                        when(userRepository.findByEmail(loginRequest.getEmail()))
                                        .thenReturn(Optional.of(user));
                        when(jwtService.generateAccessToken(user.getEmail(), user.getRole()))
                                        .thenReturn(accessToken);
                        when(jwtService.generateRefreshToken(user.getEmail(), user.getRole()))
                                        .thenReturn(refreshToken);

                        AuthResponse response = authService.login(loginRequest);

                        assertThat(response).isNotNull();
                        assertThat(response.getAccessToken()).isEqualTo(accessToken);
                        assertThat(response.getRefreshToken()).isEqualTo(refreshToken);

                        verify(authenticationManager).authenticate(
                                        new UsernamePasswordAuthenticationToken(
                                                        loginRequest.getEmail(),
                                                        loginRequest.getPassword()));
                        verify(userRepository).findByEmail(loginRequest.getEmail());
                        verify(jwtService).generateAccessToken(user.getEmail(), user.getRole());
                        verify(jwtService).generateRefreshToken(user.getEmail(), user.getRole());
                }

                @Test
                @DisplayName("Should throw NotFoundException when user not found")
                void shouldThrowNotFoundExceptionWhenUserNotFound() {
                        when(userRepository.findByEmail(loginRequest.getEmail()))
                                        .thenReturn(Optional.empty());

                        assertThatThrownBy(() -> authService.login(loginRequest))
                                        .isInstanceOf(NotFoundException.class)
                                        .hasMessage(loginRequest.getEmail());

                        verify(authenticationManager).authenticate(any());
                        verify(userRepository).findByEmail(loginRequest.getEmail());
                        verify(jwtService, never()).generateAccessToken(anyString(), any());
                }
        }

        @Nested
        @DisplayName("Refresh Token Tests")
        class RefreshTokenTests {

                @Test
                @DisplayName("Should refresh token successfully with valid refresh token")
                void shouldRefreshTokenSuccessfully() {
                        String refreshToken = "valid-refresh-token";
                        String newAccessToken = "new-access-token";
                        String userEmail = "test@example.com";

                        when(jwtService.isRefreshTokenValid(refreshToken))
                                        .thenReturn(true);
                        when(jwtService.extractEmailFromRefreshToken(refreshToken))
                                        .thenReturn(userEmail);
                        when(userRepository.findByEmail(userEmail))
                                        .thenReturn(Optional.of(user));
                        when(jwtService.generateAccessToken(userEmail, user.getRole()))
                                        .thenReturn(newAccessToken);

                        String result = authService.refreshToken(refreshToken);

                        assertThat(result).isEqualTo(newAccessToken);

                        verify(jwtService).isRefreshTokenValid(refreshToken);
                        verify(jwtService).extractEmailFromRefreshToken(refreshToken);
                        verify(userRepository).findByEmail(userEmail);
                        verify(jwtService).generateAccessToken(userEmail, user.getRole());
                }

                @Test
                @DisplayName("Should throw InvalidTokenException when refresh token is invalid")
                void shouldThrowInvalidTokenExceptionWhenTokenInvalid() {
                        String invalidToken = "invalid-refresh-token";

                        when(jwtService.isRefreshTokenValid(invalidToken))
                                        .thenReturn(false);

                        assertThatThrownBy(() -> authService.refreshToken(invalidToken))
                                        .isInstanceOf(InvalidTokenException.class)
                                        .hasMessage("Invalid Refresh Token");

                        verify(jwtService).isRefreshTokenValid(invalidToken);
                        verify(jwtService, never()).extractEmailFromRefreshToken(anyString());
                        verify(userRepository, never()).findByEmail(anyString());
                }

                @Test
                @DisplayName("Should throw NotFoundException when user not found during refresh")
                void shouldThrowNotFoundExceptionWhenUserNotFoundDuringRefresh() {
                        String refreshToken = "valid-refresh-token";
                        String userEmail = "nonexistent@example.com";

                        when(jwtService.isRefreshTokenValid(refreshToken))
                                        .thenReturn(true);
                        when(jwtService.extractEmailFromRefreshToken(refreshToken))
                                        .thenReturn(userEmail);
                        when(userRepository.findByEmail(userEmail))
                                        .thenReturn(Optional.empty());

                        assertThatThrownBy(() -> authService.refreshToken(refreshToken))
                                        .isInstanceOf(NotFoundException.class)
                                        .hasMessage(userEmail);

                        verify(jwtService).isRefreshTokenValid(refreshToken);
                        verify(jwtService).extractEmailFromRefreshToken(refreshToken);
                        verify(userRepository).findByEmail(userEmail);
                        verify(jwtService, never()).generateAccessToken(anyString(), any());
                }
        }
}