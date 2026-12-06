package com.pey.api.features.peoples.application.usecases;

import com.pey.api.features.peoples.application.dto.response.PersonResponse;
import com.pey.api.features.peoples.application.services.OwnPersonFinder;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class GetPerson {

    private final OwnPersonFinder finder;

    public PersonResponse execute(Long userId) {
        return PersonResponse.from(finder.findPerson(finder.findUser(userId)));
    }
}
