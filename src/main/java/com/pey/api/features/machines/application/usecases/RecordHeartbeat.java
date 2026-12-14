package com.pey.api.features.machines.application.usecases;

import com.pey.api.features.machines.application.dto.request.HeartbeatRequest;
import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.machines.domain.services.MachineAuthenticator;
import com.pey.api.features.machines.domain.services.MachinePresence;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class RecordHeartbeat {

    private final MachineAuthenticator authenticator;
    private final MachinePresence presence;

    public void execute(String machineKey, HeartbeatRequest request) {
        Machine machine = authenticator.authenticate(machineKey);
        presence.heartbeat(machine, request == null ? null : request.firmwareVersion());
    }
}
