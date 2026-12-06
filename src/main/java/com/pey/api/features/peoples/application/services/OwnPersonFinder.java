package com.pey.api.features.peoples.application.services;

import com.pey.api.core.exception.NotFoundException;
import com.pey.api.features.peoples.domain.entities.Person;
import com.pey.api.features.peoples.domain.repositories.PersonRepository;
import com.pey.api.features.users.domain.entities.User;
import com.pey.api.features.users.domain.repositories.UserRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class OwnPersonFinder {

    private final UserRepository userRepository;
    private final PersonRepository personRepository;

    public User findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Persona no encontrada"));
    }

    public Person findPerson(User user) {
        return personRepository.findById(user.getPeopleId())
                .orElseThrow(() -> new NotFoundException("Persona no encontrada"));
    }
}
