package com.pey.api.features.machines.application.usecases;

import com.pey.api.features.machines.application.dto.response.MachineKeyResponse;
import com.pey.api.features.machines.application.services.MachineResponder;
import com.pey.api.features.machines.application.services.OwnedMachineFinder;
import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.machines.domain.gateways.MachineKeyService;
import com.pey.api.features.machines.domain.repositories.MachineRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class RotateMachineKey {

    private final OwnedMachineFinder finder;
    private final MachineRepository machineRepository;
    private final MachineKeyService keyService;
    private final MachineResponder responder;

    public MachineKeyResponse execute(Long userId, Long machineId) {
        Machine machine = finder.find(userId, machineId);
        String apiKey = keyService.generate();
        machine.rotateKey(keyService.hash(apiKey));
        return new MachineKeyResponse(responder.one(machineRepository.save(machine)), apiKey);
    }
}
