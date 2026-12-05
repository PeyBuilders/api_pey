package com.pey.api.features.auth.application.usecases;

import com.pey.api.core.exception.UnauthorizedException;
import com.pey.api.core.security.TokenVerifier;
import com.pey.api.features.auth.application.dto.response.AuthResult;
import com.pey.api.features.auth.application.services.SessionIssuer;
import com.pey.api.features.users.domain.entities.User;
import com.pey.api.features.users.domain.repositories.UserRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class RefreshSession {

    private final UserRepository userRepository;
    private final TokenVerifier tokenVerifier;
    private final SessionIssuer sessionIssuer;

    public AuthResult execute(String refreshToken) {
        Long userId = tokenVerifier.parseRefreshToken(refreshToken);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UnauthorizedException("Sesión inválida"));
        return sessionIssuer.issue(user);
    }
}
