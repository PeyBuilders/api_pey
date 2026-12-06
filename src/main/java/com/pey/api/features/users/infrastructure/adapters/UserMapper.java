package com.pey.api.features.users.infrastructure.adapters;

import com.pey.api.features.users.domain.entities.User;

public final class UserMapper {

    private UserMapper() {
    }

    public static UserJpaEntity toEntity(User user) {
        UserJpaEntity entity = new UserJpaEntity();
        entity.setId(user.getId());
        entity.setEmail(user.getEmail());
        entity.setPasswordHash(user.getPasswordHash());
        entity.setPeopleId(user.getPeopleId());
        entity.setCreatedAt(user.getCreatedAt());
        return entity;
    }

    public static User toDomain(UserJpaEntity entity) {
        return User.builder()
                .id(entity.getId())
                .email(entity.getEmail())
                .passwordHash(entity.getPasswordHash())
                .peopleId(entity.getPeopleId())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
