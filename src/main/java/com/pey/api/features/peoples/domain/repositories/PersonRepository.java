package com.pey.api.features.peoples.domain.repositories;

import com.pey.api.features.peoples.domain.entities.Person;

import java.util.Optional;

public interface PersonRepository {
    Person save(Person person);

    Optional<Person> findById(Long id);

    void deleteById(Long id);
}
