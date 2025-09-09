package com.gustavo.challenge.application.service;

import com.gustavo.challenge.domain.exception.InvalidTokenException;
import com.gustavo.challenge.domain.exception.AlreadyExistsException;
import com.gustavo.challenge.domain.exception.NotFoundException;
import com.gustavo.challenge.domain.model.User;
import com.gustavo.challenge.domain.repository.UserRepository;
import com.gustavo.challenge.infrastructure.web.dto.request.LoginRequest;
import com.gustavo.challenge.infrastructure.web.dto.request.RegisterRequest;
import com.gustavo.challenge.infrastructure.web.dto.response.AuthResponse;
import com.gustavo.challenge.infrastructure.web.mapper.UserMapper;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserMapper userMapper;

    public User register(RegisterRequest request) {
        validateEmailNotExists(request.getEmail());

        User user = userMapper.toEntity(request, passwordEncoder.encode(request.getPassword()));
        return userRepository.save(user);
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        User user = getUserByEmail(request.getEmail());
        return generateAuthResponse(user);
    }

    public String refreshToken(String token) {
        if (!jwtService.isRefreshTokenValid(token)) {
            throw new InvalidTokenException("Invalid Refresh Token");
        }

        User user = getUserByEmail(jwtService.extractEmailFromRefreshToken(token));
        return jwtService.generateAccessToken(user.getEmail(), user.getRole());
    }

    private void validateEmailNotExists(String email) {
        if (userRepository.findByEmail(email).isPresent()) {
            throw new AlreadyExistsException(email);
        }
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException(email));
    }

    private AuthResponse generateAuthResponse(User user) {
        var accessToken = jwtService.generateAccessToken(user.getEmail(), user.getRole());
        var refreshToken = jwtService.generateRefreshToken(user.getEmail(), user.getRole());
        return new AuthResponse(accessToken, refreshToken);
    }
}