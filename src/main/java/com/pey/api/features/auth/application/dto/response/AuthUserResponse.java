package com.pey.api.features.auth.application.dto.response;

import com.pey.api.features.peoples.domain.entities.Person;
import com.pey.api.features.users.domain.entities.User;

import java.time.LocalDateTime;

public record AuthUserResponse(Long id, String name, String secondName, String lastName, String secondLastName,
                               String email, LocalDateTime createdAt) {
    public static AuthUserResponse from(User user, Person person) {
        return new AuthUserResponse(user.getId(), person.getName(), person.getSecondName(), person.getLastName(),
                person.getSecondLastName(), user.getEmail(), user.getCreatedAt());
    }
}
