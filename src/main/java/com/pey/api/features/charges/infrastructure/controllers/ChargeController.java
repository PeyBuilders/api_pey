package com.pey.api.features.charges.infrastructure.controllers;

import com.pey.api.core.web.RequestReader;
import com.pey.api.features.charges.application.dto.request.CreateQrRequest;
import com.pey.api.features.charges.application.usecases.CreateQr;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

@RequiredArgsConstructor
public class ChargeController {

    private final CreateQr createQr;
    private final RequestReader reader;

    public ServerResponse createQr(ServerRequest request) throws Exception {
        CreateQrRequest body = reader.body(request, CreateQrRequest.class);
        return ServerResponse.status(HttpStatus.CREATED).body(createQr.execute(reader.userId(request), body));
    }
}
