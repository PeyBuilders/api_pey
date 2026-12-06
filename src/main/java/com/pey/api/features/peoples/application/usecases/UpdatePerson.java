package com.pey.api.features.peoples.application.usecases;

import com.pey.api.features.peoples.application.dto.request.UpdatePersonRequest;
import com.pey.api.features.peoples.application.dto.response.PersonResponse;
import com.pey.api.features.peoples.application.services.OwnPersonFinder;
import com.pey.api.features.peoples.domain.entities.Person;
import com.pey.api.features.peoples.domain.repositories.PersonRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UpdatePerson {

    private final OwnPersonFinder finder;
    private final PersonRepository personRepository;

    public PersonResponse execute(Long userId, UpdatePersonRequest request) {
        Person person = finder.findPerson(finder.findUser(userId));
        person.rename(request.name(), request.secondName(), request.lastName(), request.secondLastName());
        return PersonResponse.from(personRepository.save(person));
    }
}
