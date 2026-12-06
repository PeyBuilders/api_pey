package com.pey.api.features.peoples.domain.entities;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Person {

    private Long id;
    private String name;
    private String secondName;
    private String lastName;
    private String secondLastName;
    private LocalDateTime createdAt;

    public static Person register(String name, String secondName, String lastName, String secondLastName) {
        return Person.builder()
                .name(name.trim())
                .secondName(blankToNull(secondName))
                .lastName(lastName.trim())
                .secondLastName(blankToNull(secondLastName))
                .build();
    }

    public void rename(String name, String secondName, String lastName, String secondLastName) {
        this.name = name.trim();
        this.secondName = blankToNull(secondName);
        this.lastName = lastName.trim();
        this.secondLastName = blankToNull(secondLastName);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
