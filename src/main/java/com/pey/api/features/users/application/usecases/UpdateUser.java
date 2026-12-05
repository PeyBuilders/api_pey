package com.pey.api.features.users.application.usecases;

import com.pey.api.core.exception.BusinessException;
import com.pey.api.core.exception.NotFoundException;
import com.pey.api.features.users.application.dto.request.UpdateUserRequest;
import com.pey.api.features.users.application.dto.response.UserResponse;
import com.pey.api.features.users.domain.entities.User;
import com.pey.api.features.users.domain.repositories.UserRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UpdateUser {

    private final UserRepository userRepository;

    public UserResponse execute(Long id, UpdateUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado"));

        String email = request.email().trim().toLowerCase();
        if (!user.getEmail().equals(email) && userRepository.existsByEmail(email)) {
            throw new BusinessException("Ya existe un usuario con ese email");
        }

        user.updateProfile(request.name().trim(), email);
        return UserResponse.from(userRepository.save(user));
    }
}
