package com.pey.api.features.users.application.usecases;

import com.pey.api.core.exception.NotFoundException;
import com.pey.api.features.users.domain.repositories.UserRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class DeleteUser {

    private final UserRepository userRepository;

    public void execute(Long id) {
        if (!userRepository.existsById(id)) {
            throw new NotFoundException("Usuario no encontrado");
        }
        userRepository.deleteById(id);
    }
}
