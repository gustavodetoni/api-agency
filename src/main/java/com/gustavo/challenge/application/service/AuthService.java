package com.gustavo.challenge.application.service;

import com.gustavo.challenge.domain.exception.InvalidTokenException;
import com.gustavo.challenge.domain.exception.AlreadyExistsException;
import com.gustavo.challenge.domain.exception.NotFoundException;
import com.gustavo.challenge.domain.model.User;
import com.gustavo.challenge.domain.repository.UserRepository;
import com.gustavo.challenge.infrastructure.dto.AuthResponse;
import com.gustavo.challenge.infrastructure.dto.LoginRequest;
import com.gustavo.challenge.infrastructure.dto.RegisterRequest;
import com.gustavo.challenge.infrastructure.mapper.UserMapper;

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

    public void register(RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new AlreadyExistsException(request.getEmail());
        }

        User user = userMapper.toEntity(request, passwordEncoder.encode(request.getPassword()));
        userRepository.save(user);
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        var user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new NotFoundException(request.getEmail()));
        var accessToken = jwtService.generateAccessToken(user.getEmail(), user.getRole());
        var refreshToken = jwtService.generateRefreshToken(user.getEmail(), user.getRole());
        var response = new AuthResponse(accessToken, refreshToken);
        return response;
    }

    public String refreshToken(String token) {
        if (!jwtService.isRefreshTokenValid(token)) {
            throw new InvalidTokenException("Invalid Refresh Token");
        }

        String email = jwtService.extractEmailFromRefreshToken(token);
        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException(email));
        return jwtService.generateAccessToken(email, user.getRole());
    }
}