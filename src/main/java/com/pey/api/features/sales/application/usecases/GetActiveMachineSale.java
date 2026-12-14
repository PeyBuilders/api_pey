package com.pey.api.features.sales.application.usecases;

import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.machines.domain.services.DeviceAccess;
import com.pey.api.features.sales.application.dto.response.ActiveMachineSaleResponse;
import com.pey.api.features.sales.application.dto.response.MachineSalePollingResponse;
import com.pey.api.features.sales.domain.repositories.MachineSaleRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class GetActiveMachineSale {

    private final DeviceAccess deviceAccess;
    private final MachineSaleRepository saleRepository;

    public MachineSalePollingResponse execute(String machineKey) {
        Machine machine = deviceAccess.open(machineKey);
        return new MachineSalePollingResponse(
                saleRepository.findPendingByMachineId(machine.getId())
                        .map(ActiveMachineSaleResponse::from)
                        .orElse(null)
        );
    }
}
