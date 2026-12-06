package com.pey.api.features.peoples.application.dto.response;

import com.pey.api.features.peoples.domain.entities.Person;

import java.time.LocalDateTime;

public record PersonResponse(Long id, String name, String secondName, String lastName, String secondLastName,
                             LocalDateTime createdAt) {
    public static PersonResponse from(Person person) {
        return new PersonResponse(person.getId(), person.getName(), person.getSecondName(), person.getLastName(),
                person.getSecondLastName(), person.getCreatedAt());
    }
}
