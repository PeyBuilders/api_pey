package com.pey.api.features.sales.infrastructure.controllers;

import com.pey.api.core.web.DeviceKeyHeader;
import com.pey.api.core.web.RequestReader;
import com.pey.api.features.sales.application.dto.request.ConfirmMachineSaleRequest;
import com.pey.api.features.sales.application.usecases.ConfirmMachineSaleDelivery;
import com.pey.api.features.sales.application.usecases.GetActiveMachineSale;
import lombok.RequiredArgsConstructor;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

@RequiredArgsConstructor
public class MachineSaleDeviceController {

    private final GetActiveMachineSale getActiveMachineSale;
    private final ConfirmMachineSaleDelivery confirmMachineSaleDelivery;
    private final RequestReader reader;

    public ServerResponse getActiveSale(ServerRequest request) {
        return ServerResponse.ok().body(getActiveMachineSale.execute(DeviceKeyHeader.from(request)));
    }

    public ServerResponse confirmSaleDelivery(ServerRequest request) throws Exception {
        ConfirmMachineSaleRequest body = reader.body(request, ConfirmMachineSaleRequest.class);
        return ServerResponse.ok()
                .body(confirmMachineSaleDelivery.execute(DeviceKeyHeader.from(request), body));
    }
}
