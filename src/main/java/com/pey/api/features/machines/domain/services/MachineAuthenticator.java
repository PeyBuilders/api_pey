package com.pey.api.features.machines.domain.services;

import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.machines.domain.exceptions.InvalidMachineKeyException;
import com.pey.api.features.machines.domain.gateways.MachineKeyService;
import com.pey.api.features.machines.domain.repositories.MachineRepository;

public class MachineAuthenticator {

    private final MachineRepository machineRepository;
    private final MachineKeyService keyService;

    public MachineAuthenticator(MachineRepository machineRepository, MachineKeyService keyService) {
        this.machineRepository = machineRepository;
        this.keyService = keyService;
    }

    public Machine authenticate(String rawKey) {
        if (rawKey == null || rawKey.isBlank()) {
            throw new InvalidMachineKeyException();
        }
        return machineRepository.findByApiKeyHash(keyService.hash(rawKey.trim()))
                .filter(Machine::isActive)
                .orElseThrow(InvalidMachineKeyException::new);
    }
}
