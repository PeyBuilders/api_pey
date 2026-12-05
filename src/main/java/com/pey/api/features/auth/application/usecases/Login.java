package com.pey.api.features.auth.application.usecases;

import com.pey.api.core.exception.UnauthorizedException;
import com.pey.api.core.security.PasswordHasher;
import com.pey.api.features.auth.application.dto.response.AuthResult;
import com.pey.api.features.auth.application.dto.request.LoginRequest;
import com.pey.api.features.auth.application.services.SessionIssuer;
import com.pey.api.features.users.domain.entities.User;
import com.pey.api.features.users.domain.repositories.UserRepository;

import java.util.Optional;

public class Login {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final SessionIssuer sessionIssuer;
    private final String dummyHash;

    public Login(UserRepository userRepository, PasswordHasher passwordHasher, SessionIssuer sessionIssuer) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.sessionIssuer = sessionIssuer;
        this.dummyHash = passwordHasher.hash("dummy-password-for-timing");
    }

    public AuthResult execute(LoginRequest request) {
        Optional<User> found = userRepository.findByEmail(request.email().trim().toLowerCase());
        String hash = found.map(User::getPasswordHash).orElse(dummyHash);
        boolean valid = passwordHasher.matches(request.password(), hash);

        if (found.isEmpty() || !valid) {
            throw new UnauthorizedException("Email o contraseña incorrectos");
        }
        return sessionIssuer.issue(found.get());
    }
}
