package com.pey.api.features.auth.infrastructure.controllers;

import com.pey.api.core.web.RequestReader;
import com.pey.api.features.auth.application.dto.response.AuthResult;
import com.pey.api.features.auth.application.dto.request.LoginRequest;
import com.pey.api.features.auth.application.dto.request.RegisterRequest;
import com.pey.api.features.auth.application.usecases.GetCurrentUser;
import com.pey.api.features.auth.application.usecases.Login;
import com.pey.api.features.auth.application.usecases.RefreshSession;
import com.pey.api.features.auth.application.usecases.Register;
import com.pey.api.features.auth.infrastructure.cookies.AuthCookies;
import jakarta.servlet.http.Cookie;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

@RequiredArgsConstructor
public class AuthController {

    private final Register register;
    private final Login login;
    private final RefreshSession refreshSession;
    private final GetCurrentUser getCurrentUser;
    private final AuthCookies authCookies;
    private final RequestReader reader;

    public ServerResponse register(ServerRequest request) throws Exception {
        RegisterRequest body = reader.body(request, RegisterRequest.class);
        return withSession(HttpStatus.CREATED, register.execute(body));
    }

    public ServerResponse login(ServerRequest request) throws Exception {
        LoginRequest body = reader.body(request, LoginRequest.class);
        return withSession(HttpStatus.OK, login.execute(body));
    }

    public ServerResponse refresh(ServerRequest request) {
        Cookie cookie = request.cookies().getFirst(AuthCookies.REFRESH_COOKIE);
        String refreshToken = cookie != null ? cookie.getValue() : null;
        return withSession(HttpStatus.OK, refreshSession.execute(refreshToken));
    }

    public ServerResponse logout(ServerRequest request) {
        return ServerResponse.noContent()
                .header(HttpHeaders.SET_COOKIE, authCookies.clearAccess().toString())
                .header(HttpHeaders.SET_COOKIE, authCookies.clearRefresh().toString())
                .build();
    }

    public ServerResponse me(ServerRequest request) {
        return ServerResponse.ok().body(getCurrentUser.execute(reader.userId(request)));
    }

    private ServerResponse withSession(HttpStatus status, AuthResult result) {
        return ServerResponse.status(status)
                .header(HttpHeaders.SET_COOKIE,
                        authCookies.access(result.accessToken()).toString())
                .header(HttpHeaders.SET_COOKIE,
                        authCookies.refresh(result.refreshToken()).toString())
                .body(result.user());
    }
}
