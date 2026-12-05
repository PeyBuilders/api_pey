package com.pey.api.features.auth.application.dto.response;

import com.pey.api.features.users.domain.entities.User;

import java.time.LocalDateTime;

public record AuthUserResponse(Long id, String name, String email, LocalDateTime createdAt) {
    public static AuthUserResponse from(User user) {
        return new AuthUserResponse(user.getId(), user.getName(), user.getEmail(), user.getCreatedAt());
    }
}
