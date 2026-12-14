package com.pey.api.features.sales.infrastructure.controllers;

import com.pey.api.core.web.DeviceKeyHeader;
import com.pey.api.core.web.RequestReader;
import com.pey.api.features.sales.application.dto.request.DeviceStartSaleRequest;
import com.pey.api.features.sales.application.dto.request.StartSaleRequest;
import com.pey.api.features.sales.application.dto.response.DeviceStartSaleResponse;
import com.pey.api.features.sales.application.usecases.CancelDeviceSale;
import com.pey.api.features.sales.application.usecases.GetDeviceConfig;
import com.pey.api.features.sales.application.usecases.GetDeviceSale;
import com.pey.api.features.sales.application.usecases.StartSale;
import lombok.RequiredArgsConstructor;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

@RequiredArgsConstructor
public class DeviceSaleController {

    private final GetDeviceConfig getDeviceConfig;
    private final StartSale startSale;
    private final GetDeviceSale getDeviceSale;
    private final CancelDeviceSale cancelDeviceSale;
    private final RequestReader reader;

    public ServerResponse config(ServerRequest request) {
        return ServerResponse.ok().body(getDeviceConfig.execute(
                DeviceKeyHeader.from(request), request.pathVariable("id")));
    }

    public ServerResponse start(ServerRequest request) throws Exception {
        DeviceStartSaleRequest body = reader.body(request, DeviceStartSaleRequest.class);
        return ServerResponse.ok().body(DeviceStartSaleResponse.from(startSale.execute(
                DeviceKeyHeader.from(request), request.pathVariable("id"), new StartSaleRequest(body.carril()))));
    }

    public ServerResponse find(ServerRequest request) {
        return ServerResponse.ok().body(getDeviceSale.execute(
                DeviceKeyHeader.from(request), request.pathVariable("id"), request.pathVariable("ventaId")));
    }

    public ServerResponse cancel(ServerRequest request) {
        return ServerResponse.ok().body(cancelDeviceSale.execute(
                DeviceKeyHeader.from(request), request.pathVariable("id"), request.pathVariable("ventaId")));
    }
}
