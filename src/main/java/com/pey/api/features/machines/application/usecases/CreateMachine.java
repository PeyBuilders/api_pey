package com.pey.api.features.machines.application.usecases;

import com.pey.api.features.machines.application.dto.request.CreateMachineRequest;
import com.pey.api.features.machines.application.dto.response.MachineKeyResponse;
import com.pey.api.features.machines.application.services.MachineResponder;
import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.machines.domain.exceptions.MachineNameTakenException;
import com.pey.api.features.machines.domain.gateways.MachineKeyService;
import com.pey.api.features.machines.domain.repositories.MachineRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CreateMachine {

    private final MachineRepository machineRepository;
    private final MachineKeyService keyService;
    private final MachineResponder responder;

    public MachineKeyResponse execute(Long userId, CreateMachineRequest request) {
        String name = request.name().trim();
        if (machineRepository.existsByUserIdAndName(userId, name)) {
            throw new MachineNameTakenException();
        }
        String apiKey = keyService.generate();
        Machine machine = machineRepository.save(
                Machine.register(userId, name, request.locationName(), keyService.hash(apiKey)));
        return new MachineKeyResponse(responder.one(machine), apiKey);
    }
}
