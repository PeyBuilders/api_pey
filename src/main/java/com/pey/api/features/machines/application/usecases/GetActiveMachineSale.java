package com.pey.api.features.machines.application.usecases;

import com.pey.api.features.machines.application.dto.response.ActiveMachineSaleResponse;
import com.pey.api.features.machines.application.dto.response.MachineSalePollingResponse;
import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.machines.domain.repositories.MachineSaleRepository;
import com.pey.api.features.machines.domain.services.MachineAuthenticator;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class GetActiveMachineSale {
    private final MachineAuthenticator authenticator;
    private final RecordHeartbeat recordHeartbeat;
    private final MachineSaleRepository saleRepository;

    public MachineSalePollingResponse execute(String machineKey) {
        Machine machine = authenticator.authenticate(machineKey);
        recordHeartbeat.execute(machineKey, null);
        return new MachineSalePollingResponse(
                saleRepository.findPendingByMachineId(machine.getId())
                        .map(ActiveMachineSaleResponse::from)
                        .orElse(null)
        );
    }
}
