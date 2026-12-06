package com.pey.api.features.peoples.infrastructure.controllers;

import com.pey.api.core.web.RequestReader;
import com.pey.api.features.peoples.application.dto.request.UpdatePersonRequest;
import com.pey.api.features.peoples.application.usecases.DeletePerson;
import com.pey.api.features.peoples.application.usecases.GetPerson;
import com.pey.api.features.peoples.application.usecases.UpdatePerson;
import lombok.RequiredArgsConstructor;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

@RequiredArgsConstructor
public class PersonController {

    private final GetPerson getPerson;
    private final UpdatePerson updatePerson;
    private final DeletePerson deletePerson;
    private final RequestReader reader;

    public ServerResponse getMe(ServerRequest request) {
        return ServerResponse.ok().body(getPerson.execute(reader.userId(request)));
    }

    public ServerResponse updateMe(ServerRequest request) throws Exception {
        UpdatePersonRequest body = reader.body(request, UpdatePersonRequest.class);
        return ServerResponse.ok().body(updatePerson.execute(reader.userId(request), body));
    }

    public ServerResponse deleteMe(ServerRequest request) {
        deletePerson.execute(reader.userId(request));
        return ServerResponse.noContent().build();
    }
}
