package com.gustavo.challenge.infrastructure.web.mapper;

import org.springframework.stereotype.Component;

import com.gustavo.challenge.domain.model.Role;
import com.gustavo.challenge.domain.model.User;
import com.gustavo.challenge.infrastructure.web.dto.request.RegisterRequest;
import com.gustavo.challenge.infrastructure.web.dto.response.UserResponse;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        if (user == null) {
            return null;
        }

        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    public User toEntity(RegisterRequest request) {
        if (request == null) {
            return null;
        }

        return User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(request.getPassword())
                .role(Role.USER)
                .build();
    }

    public User toEntity(RegisterRequest request, String encodedPassword) {
        if (request == null) {
            return null;
        }

        return User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(encodedPassword)
                .role(Role.USER)
                .build();
    }
}