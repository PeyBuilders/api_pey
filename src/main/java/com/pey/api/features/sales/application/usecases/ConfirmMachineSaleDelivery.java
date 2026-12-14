package com.pey.api.features.sales.application.usecases;

import com.pey.api.features.sales.application.dto.request.ConfirmMachineSaleRequest;
import com.pey.api.features.sales.application.dto.response.ConfirmMachineSaleResponse;
import com.pey.api.features.sales.application.services.SaleDeliveryRecorder;
import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.machines.domain.services.MachineAuthenticator;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ConfirmMachineSaleDelivery {

    private final MachineAuthenticator authenticator;
    private final SaleDeliveryRecorder recorder;

    public ConfirmMachineSaleResponse execute(String machineKey, ConfirmMachineSaleRequest request) {
        Machine machine = authenticator.authenticate(machineKey);
        return recorder.record(machine, request.saleId(), request.delivered());
    }
}
