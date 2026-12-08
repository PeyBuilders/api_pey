package com.pey.api.features.machines.application.usecases;

import com.pey.api.features.machines.application.dto.response.MachineResponse;
import com.pey.api.features.machines.application.services.MachineResponder;
import com.pey.api.features.machines.application.services.OwnedMachineFinder;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class GetMachine {

    private final OwnedMachineFinder finder;
    private final MachineResponder responder;

    public MachineResponse execute(Long userId, Long machineId) {
        return responder.one(finder.find(userId, machineId));
    }
}
