package com.pey.api.features.sales.infrastructure.controllers;

import com.pey.api.core.web.RequestReader;
import com.pey.api.features.sales.application.dto.request.StartSaleRequest;
import com.pey.api.features.sales.application.usecases.StartSale;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

@RequiredArgsConstructor
public class SalesDeviceController {
    private static final String MACHINE_KEY_HEADER = "X-Machine-Key";

    private final StartSale startSale;
    private final RequestReader reader;

    public ServerResponse start(ServerRequest request) throws Exception {
        StartSaleRequest body = reader.body(request, StartSaleRequest.class);
        return ServerResponse.status(HttpStatus.CREATED)
                .body(startSale.execute(request.headers().firstHeader(MACHINE_KEY_HEADER), body));
    }
}
