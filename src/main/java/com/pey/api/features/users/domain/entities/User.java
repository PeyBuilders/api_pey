package com.pey.api.features.users.domain.entities;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class User {

    private Long id;
    private String email;
    private String passwordHash;
    private Long peopleId;
    private LocalDateTime createdAt;

    public void changeEmail(String email) {
        this.email = email;
    }
}
