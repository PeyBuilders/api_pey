package com.pey.api.features.auth.application.services;

import com.pey.api.core.security.TokenIssuer;
import com.pey.api.features.auth.application.dto.response.AuthResult;
import com.pey.api.features.auth.application.dto.response.AuthUserResponse;
import com.pey.api.features.users.domain.entities.User;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SessionIssuer {

    private final TokenIssuer tokenIssuer;

    public AuthResult issue(User user) {
        return new AuthResult(
                AuthUserResponse.from(user),
                tokenIssuer.generateAccessToken(user.getId()),
                tokenIssuer.generateRefreshToken(user.getId()));
    }
}
