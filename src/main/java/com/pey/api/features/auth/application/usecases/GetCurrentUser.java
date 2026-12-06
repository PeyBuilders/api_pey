package com.pey.api.features.auth.application.usecases;

import com.pey.api.core.exception.UnauthorizedException;
import com.pey.api.features.auth.application.dto.response.AuthUserResponse;
import com.pey.api.features.auth.application.services.AuthUserAssembler;
import com.pey.api.features.users.domain.repositories.UserRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class GetCurrentUser {

    private final UserRepository userRepository;
    private final AuthUserAssembler userAssembler;

    public AuthUserResponse execute(Long userId) {
        return userRepository.findById(userId)
                .map(userAssembler::assemble)
                .orElseThrow(() -> new UnauthorizedException("Sesión inválida"));
    }
}
