package com.pey.api.features.auth.application.services;

import com.pey.api.core.exception.UnauthorizedException;
import com.pey.api.features.auth.application.dto.response.AuthUserResponse;
import com.pey.api.features.peoples.domain.entities.Person;
import com.pey.api.features.peoples.domain.repositories.PersonRepository;
import com.pey.api.features.users.domain.entities.User;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class AuthUserAssembler {

    private final PersonRepository personRepository;

    public AuthUserResponse assemble(User user) {
        Person person = personRepository.findById(user.getPeopleId())
                .orElseThrow(() -> new UnauthorizedException("Sesión inválida"));
        return AuthUserResponse.from(user, person);
    }
}
