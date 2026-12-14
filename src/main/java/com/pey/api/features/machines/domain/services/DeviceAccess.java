package com.pey.api.features.machines.domain.services;

import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.machines.domain.exceptions.MachineNotFoundException;

public class DeviceAccess {

    private final MachineAuthenticator authenticator;
    private final MachinePresence presence;

    public DeviceAccess(MachineAuthenticator authenticator, MachinePresence presence) {
        this.authenticator = authenticator;
        this.presence = presence;
    }

    public Machine open(String machineKey) {
        Machine machine = authenticator.authenticate(machineKey);
        presence.heartbeat(machine, null);
        return machine;
    }

    public Machine open(String machineKey, String machineId) {
        Machine machine = authenticator.authenticate(machineKey);
        if (!DeviceIds.parse(machineId).filter(machine.getId()::equals).isPresent()) {
            throw new MachineNotFoundException();
        }
        presence.heartbeat(machine, null);
        return machine;
    }
}
