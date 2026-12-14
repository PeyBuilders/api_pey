package com.pey.api.features.machines.domain.services;

import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.machines.domain.entities.MachineEvent;
import com.pey.api.features.machines.domain.entities.MachineEventType;
import com.pey.api.features.machines.domain.entities.MachineStatus;
import com.pey.api.features.machines.domain.repositories.MachineEventRepository;
import com.pey.api.features.machines.domain.repositories.MachineStatusRepository;
import java.time.Clock;
import java.time.LocalDateTime;

public class MachinePresence {

    private final MachineStatusRepository statusRepository;
    private final MachineEventRepository eventRepository;
    private final Clock clock;

    public MachinePresence(MachineStatusRepository statusRepository, MachineEventRepository eventRepository,
                           Clock clock) {
        this.statusRepository = statusRepository;
        this.eventRepository = eventRepository;
        this.clock = clock;
    }

    public void heartbeat(Machine machine, String firmwareVersion) {
        LocalDateTime now = LocalDateTime.now(clock);
        MachineStatus status = statusRepository.findByMachineId(machine.getId())
                .orElseGet(() -> MachineStatus.unknown(machine.getId()));
        boolean wasOnline = status.isOnline(now);
        status.heartbeat(firmwareVersion, now);
        statusRepository.save(status);
        if (!wasOnline) {
            eventRepository.save(MachineEvent.record(machine.getId(), MachineEventType.ONLINE, null));
        }
    }
}
