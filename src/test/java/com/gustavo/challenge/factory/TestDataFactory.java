package com.gustavo.challenge.factory;

import com.gustavo.challenge.domain.model.Role;
import com.gustavo.challenge.domain.model.User;
import com.gustavo.challenge.infrastructure.web.dto.request.LoginRequest;
import com.gustavo.challenge.infrastructure.web.dto.request.RegisterRequest;

import java.time.ZonedDateTime;
import java.util.UUID;

public class TestDataFactory {

    public static RegisterRequest createValidRegisterRequest() {
        return RegisterRequest.builder()
                .name("Test User")
                .email("test@example.com")
                .password("password123")
                .build();
    }

    public static RegisterRequest createRegisterRequestWithEmail(String email) {
        return RegisterRequest.builder()
                .name("Test User")
                .email(email)
                .password("password123")
                .build();
    }

    public static LoginRequest createValidLoginRequest() {
        return LoginRequest.builder()
                .email("test@example.com")
                .password("password123")
                .build();
    }

    public static LoginRequest createLoginRequestWithCredentials(String email, String password) {
        return LoginRequest.builder()
                .email(email)
                .password(password)
                .build();
    }

    public static User createValidUser() {
        return User.builder()
                .id(UUID.randomUUID())
                .name("Test User")
                .email("test@example.com")
                .password("$2a$10$encoded.password.hash")
                .role(Role.USER)
                .createdAt(ZonedDateTime.now())
                .updatedAt(ZonedDateTime.now())
                .build();
    }

    public static User createUserWithEmail(String email) {
        return User.builder()
                .id(UUID.randomUUID())
                .name("Test User")
                .email(email)
                .password("$2a$10$encoded.password.hash")
                .role(Role.USER)
                .createdAt(ZonedDateTime.now())
                .updatedAt(ZonedDateTime.now())
                .build();
    }

    public static User createAdminUser() {
        return User.builder()
                .id(UUID.randomUUID())
                .name("Admin User")
                .email("admin@example.com")
                .password("$2a$10$encoded.password.hash")
                .role(Role.ADMIN)
                .createdAt(ZonedDateTime.now())
                .updatedAt(ZonedDateTime.now())
                .build();
    }
}