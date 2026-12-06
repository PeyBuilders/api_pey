package com.pey.api.features.peoples.infrastructure.adapters;

import com.pey.api.features.peoples.domain.entities.Person;
import com.pey.api.features.peoples.domain.repositories.PersonRepository;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

@RequiredArgsConstructor
public class MySQLPersonRepository implements PersonRepository {

    private final PersonJpaRepository jpaRepository;

    @Override
    public Person save(Person person) {
        return PersonMapper.toDomain(jpaRepository.save(PersonMapper.toEntity(person)));
    }

    @Override
    public Optional<Person> findById(Long id) {
        return jpaRepository.findById(id).map(PersonMapper::toDomain);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }
}
