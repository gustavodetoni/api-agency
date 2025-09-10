package com.gustavo.challenge.application.usecase;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.gustavo.challenge.application.port.out.UserRepositoryPort;
import com.gustavo.challenge.application.shared.UseCase;
import com.gustavo.challenge.domain.exception.AlreadyExistsException;
import com.gustavo.challenge.domain.model.User;
import com.gustavo.challenge.infrastructure.web.dto.request.RegisterRequest;
import com.gustavo.challenge.infrastructure.web.dto.response.UserResponse;
import com.gustavo.challenge.infrastructure.web.mapper.UserMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class RegisterUserUseCase implements UseCase<RegisterRequest, UserResponse> {

    private final UserRepositoryPort userRepositoryPort;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Override
    public UserResponse execute(RegisterRequest request) {
        log.info("Iniciando registro de novo usuário: {}", request.getEmail());

        validateEmailNotExists(request.getEmail());

        User user = userMapper.toEntity(request, passwordEncoder.encode(request.getPassword()));
        User savedUser = userRepositoryPort.save(user);

        log.info("Usuário registrado com sucesso: {} - ID: {}", savedUser.getEmail(), savedUser.getId());
        return userMapper.toResponse(savedUser);
    }

    private void validateEmailNotExists(String email) {
        if (userRepositoryPort.existsByEmail(email)) {
            log.warn("Tentativa de registro com email já existente: {}", email);
            throw new AlreadyExistsException(email);
        }
    }
}