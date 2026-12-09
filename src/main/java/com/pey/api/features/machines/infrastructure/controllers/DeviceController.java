package com.pey.api.features.machines.infrastructure.controllers;

import com.pey.api.core.web.RequestReader;
import com.pey.api.features.machines.application.dto.request.ConfirmMachineSaleRequest;
import com.pey.api.features.machines.application.dto.request.HeartbeatRequest;
import com.pey.api.features.machines.application.dto.request.ReportMachineEventRequest;
import com.pey.api.features.machines.application.usecases.ConfirmMachineSaleDelivery;
import com.pey.api.features.machines.application.usecases.GetActiveMachineSale;
import com.pey.api.features.machines.application.usecases.RecordHeartbeat;
import com.pey.api.features.machines.application.usecases.ReportMachineEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

@RequiredArgsConstructor
public class DeviceController {
    public static final String MACHINE_KEY_HEADER = "X-Machine-Key";

    private final RecordHeartbeat recordHeartbeat;
    private final ReportMachineEvent reportMachineEvent;
    private final GetActiveMachineSale getActiveMachineSale;
    private final ConfirmMachineSaleDelivery confirmMachineSaleDelivery;
    private final RequestReader reader;

    public ServerResponse heartbeat(ServerRequest request) throws Exception {
        HeartbeatRequest body = reader.optionalBody(request, HeartbeatRequest.class);
        recordHeartbeat.execute(machineKey(request), body);
        return ServerResponse.noContent().build();
    }

    public ServerResponse reportEvent(ServerRequest request) throws Exception {
        ReportMachineEventRequest body = reader.body(request, ReportMachineEventRequest.class);
        return ServerResponse.status(HttpStatus.CREATED).body(reportMachineEvent.execute(machineKey(request), body));
    }

    public ServerResponse getActiveSale(ServerRequest request) {
        return ServerResponse.ok().body(getActiveMachineSale.execute(machineKey(request)));
    }

    public ServerResponse confirmSaleDelivery(ServerRequest request) throws Exception {
        ConfirmMachineSaleRequest body = reader.body(request, ConfirmMachineSaleRequest.class);
        return ServerResponse.ok().body(confirmMachineSaleDelivery.execute(machineKey(request), body));
    }

    private String machineKey(ServerRequest request) {
        return request.headers().firstHeader(MACHINE_KEY_HEADER);
    }
}
