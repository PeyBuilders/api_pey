package com.pey.api.features.peoples.application.usecases;

import com.pey.api.core.transaction.TransactionRunner;
import com.pey.api.features.peoples.application.services.OwnPersonFinder;
import com.pey.api.features.peoples.domain.repositories.PersonRepository;
import com.pey.api.features.users.domain.entities.User;
import com.pey.api.features.users.domain.repositories.UserRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class DeletePerson {

    private final OwnPersonFinder finder;
    private final UserRepository userRepository;
    private final PersonRepository personRepository;
    private final TransactionRunner transactionRunner;

    public void execute(Long userId) {
        User user = finder.findUser(userId);
        transactionRunner.run(() -> {
            userRepository.deleteById(user.getId());
            personRepository.deleteById(user.getPeopleId());
            return null;
        });
    }
}
