package com.pey.api.features.machines.application.usecases;

import com.pey.api.features.machines.application.dto.request.HeartbeatRequest;
import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.machines.domain.entities.MachineEvent;
import com.pey.api.features.machines.domain.entities.MachineEventType;
import com.pey.api.features.machines.domain.entities.MachineStatus;
import com.pey.api.features.machines.domain.repositories.MachineEventRepository;
import com.pey.api.features.machines.domain.repositories.MachineStatusRepository;
import com.pey.api.features.machines.domain.services.MachineAuthenticator;
import lombok.RequiredArgsConstructor;

import java.time.Clock;
import java.time.LocalDateTime;

@RequiredArgsConstructor
public class RecordHeartbeat {

    private final MachineAuthenticator authenticator;
    private final MachineStatusRepository statusRepository;
    private final MachineEventRepository eventRepository;
    private final Clock clock;

    public void execute(String machineKey, HeartbeatRequest request) {
        Machine machine = authenticator.authenticate(machineKey);
        LocalDateTime now = LocalDateTime.now(clock);
        MachineStatus status = statusRepository.findByMachineId(machine.getId())
                .orElseGet(() -> MachineStatus.unknown(machine.getId()));

        boolean wasOnline = status.isOnline(now);
        status.heartbeat(request == null ? null : request.firmwareVersion(), now);
        statusRepository.save(status);

        if (!wasOnline) {
            eventRepository.save(MachineEvent.record(machine.getId(), MachineEventType.ONLINE, null));
        }
    }
}
