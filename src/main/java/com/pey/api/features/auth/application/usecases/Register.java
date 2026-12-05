package com.pey.api.features.auth.application.usecases;

import com.pey.api.core.exception.BusinessException;
import com.pey.api.core.security.PasswordHasher;
import com.pey.api.features.auth.application.dto.response.AuthResult;
import com.pey.api.features.auth.application.dto.request.RegisterRequest;
import com.pey.api.features.auth.application.services.SessionIssuer;
import com.pey.api.features.users.domain.entities.User;
import com.pey.api.features.users.domain.repositories.UserRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class Register {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final SessionIssuer sessionIssuer;

    public AuthResult execute(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new BusinessException("Ya existe un usuario con ese email");
        }

        User user = userRepository.save(User.builder()
                .name(request.name().trim())
                .email(email)
                .passwordHash(passwordHasher.hash(request.password()))
                .build());

        return sessionIssuer.issue(user);
    }
}
