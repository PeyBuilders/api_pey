package com.pey.api.features.machines.infrastructure.controllers;

import com.pey.api.core.web.DeviceKeyHeader;
import com.pey.api.core.web.RequestReader;
import com.pey.api.features.machines.application.dto.request.ReportDeviceDeliveryRequest;
import com.pey.api.features.machines.application.usecases.ReportDeviceDelivery;
import lombok.RequiredArgsConstructor;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

@RequiredArgsConstructor
public class DeviceDeliveryController {

    private final ReportDeviceDelivery reportDeviceDelivery;
    private final RequestReader reader;

    public ServerResponse report(ServerRequest request) throws Exception {
        ReportDeviceDeliveryRequest body = reader.body(request, ReportDeviceDeliveryRequest.class);
        return ServerResponse.ok().body(reportDeviceDelivery.execute(
                DeviceKeyHeader.from(request),
                request.pathVariable("id"),
                request.pathVariable("ventaId"),
                body));
    }
}
