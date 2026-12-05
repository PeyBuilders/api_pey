package com.pey.api.features.auth.infrastructure.dependencies;

import com.pey.api.core.security.CookieProperties;
import com.pey.api.core.security.JwtProperties;
import com.pey.api.core.security.PasswordHasher;
import com.pey.api.core.security.TokenIssuer;
import com.pey.api.core.security.TokenVerifier;
import com.pey.api.core.web.RequestReader;
import com.pey.api.features.auth.application.services.SessionIssuer;
import com.pey.api.features.auth.application.usecases.GetCurrentUser;
import com.pey.api.features.auth.application.usecases.Login;
import com.pey.api.features.auth.application.usecases.RefreshSession;
import com.pey.api.features.auth.application.usecases.Register;
import com.pey.api.features.auth.infrastructure.controllers.AuthController;
import com.pey.api.features.auth.infrastructure.cookies.AuthCookies;
import com.pey.api.features.auth.infrastructure.routes.AuthRoutes;
import com.pey.api.features.users.domain.repositories.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AuthDependencies {

    @Bean
    public SessionIssuer sessionIssuer(TokenIssuer tokenIssuer) {
        return new SessionIssuer(tokenIssuer);
    }

    @Bean
    public Register register(UserRepository userRepository, PasswordHasher passwordHasher,
                             SessionIssuer sessionIssuer) {
        return new Register(userRepository, passwordHasher, sessionIssuer);
    }

    @Bean
    public Login login(UserRepository userRepository, PasswordHasher passwordHasher, SessionIssuer sessionIssuer) {
        return new Login(userRepository, passwordHasher, sessionIssuer);
    }

    @Bean
    public RefreshSession refreshSession(UserRepository userRepository, TokenVerifier tokenVerifier,
                                         SessionIssuer sessionIssuer) {
        return new RefreshSession(userRepository, tokenVerifier, sessionIssuer);
    }

    @Bean
    public GetCurrentUser getCurrentUser(UserRepository userRepository) {
        return new GetCurrentUser(userRepository);
    }

    @Bean
    public AuthCookies authCookies(CookieProperties cookieProperties, JwtProperties jwtProperties) {
        return new AuthCookies(cookieProperties, jwtProperties, AuthRoutes.BASE);
    }

    @Bean
    public AuthController authController(Register register, Login login, RefreshSession refreshSession,
                                         GetCurrentUser getCurrentUser, AuthCookies authCookies,
                                         RequestReader reader) {
        return new AuthController(register, login, refreshSession, getCurrentUser, authCookies, reader);
    }
}
