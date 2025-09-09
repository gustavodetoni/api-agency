package com.gustavo.challenge.infrastructure.web.dto.response;

import java.time.ZonedDateTime;
import java.util.UUID;

import com.gustavo.challenge.domain.model.Role;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {
    private UUID id;
    private String name;
    private String email;
    private Role role;
    private ZonedDateTime createdAt;
    private ZonedDateTime updatedAt;
}