package com.pey.api.features.users.infrastructure.controllers;

import com.pey.api.core.web.RequestReader;
import com.pey.api.features.users.application.dto.request.UpdateUserRequest;
import com.pey.api.features.users.application.usecases.DeleteUser;
import com.pey.api.features.users.application.usecases.UpdateUser;
import lombok.RequiredArgsConstructor;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

@RequiredArgsConstructor
public class UserController {

    private final UpdateUser updateUser;
    private final DeleteUser deleteUser;
    private final RequestReader reader;

    public ServerResponse updateMe(ServerRequest request) throws Exception {
        UpdateUserRequest body = reader.body(request, UpdateUserRequest.class);
        return ServerResponse.ok().body(updateUser.execute(reader.userId(request), body));
    }

    public ServerResponse deleteMe(ServerRequest request) {
        deleteUser.execute(reader.userId(request));
        return ServerResponse.noContent().build();
    }
}
