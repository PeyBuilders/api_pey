package com.pey.api.features.auth.application.usecases;

import com.pey.api.core.exception.BusinessException;
import com.pey.api.core.security.PasswordHasher;
import com.pey.api.core.transaction.TransactionRunner;
import com.pey.api.features.auth.application.dto.request.RegisterRequest;
import com.pey.api.features.auth.application.dto.response.AuthResult;
import com.pey.api.features.auth.application.services.SessionIssuer;
import com.pey.api.features.peoples.domain.entities.Person;
import com.pey.api.features.peoples.domain.repositories.PersonRepository;
import com.pey.api.features.users.domain.entities.User;
import com.pey.api.features.users.domain.repositories.UserRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class Register {

    private final UserRepository userRepository;
    private final PersonRepository personRepository;
    private final PasswordHasher passwordHasher;
    private final SessionIssuer sessionIssuer;
    private final TransactionRunner transactionRunner;

    public AuthResult execute(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new BusinessException("Ya existe un usuario con ese email");
        }

        String passwordHash = passwordHasher.hash(request.password());

        User user = transactionRunner.run(() -> {
            Person person = personRepository.save(Person.register(
                    request.name(), request.secondName(), request.lastName(), request.secondLastName()));
            return userRepository.save(User.builder()
                    .email(email)
                    .passwordHash(passwordHash)
                    .peopleId(person.getId())
                    .build());
        });

        return sessionIssuer.issue(user);
    }
}
