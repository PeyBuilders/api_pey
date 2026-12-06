package com.pey.api.features.peoples.infrastructure.adapters;

import com.pey.api.features.peoples.domain.entities.Person;

public final class PersonMapper {

    private PersonMapper() {
    }

    public static PersonJpaEntity toEntity(Person person) {
        PersonJpaEntity entity = new PersonJpaEntity();
        entity.setId(person.getId());
        entity.setName(person.getName());
        entity.setSecondName(person.getSecondName());
        entity.setLastName(person.getLastName());
        entity.setSecondLastName(person.getSecondLastName());
        entity.setCreatedAt(person.getCreatedAt());
        return entity;
    }

    public static Person toDomain(PersonJpaEntity entity) {
        return Person.builder()
                .id(entity.getId())
                .name(entity.getName())
                .secondName(entity.getSecondName())
                .lastName(entity.getLastName())
                .secondLastName(entity.getSecondLastName())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
