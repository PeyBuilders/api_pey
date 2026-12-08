package com.pey.api.features.machines.application.usecases;

import com.pey.api.features.machines.application.dto.request.ReportMachineEventRequest;
import com.pey.api.features.machines.application.dto.response.MachineEventResponse;
import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.machines.domain.entities.MachineEvent;
import com.pey.api.features.machines.domain.repositories.MachineEventRepository;
import com.pey.api.features.machines.domain.services.MachineAuthenticator;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ReportMachineEvent {

    private final MachineAuthenticator authenticator;
    private final MachineEventRepository eventRepository;

    public MachineEventResponse execute(String machineKey, ReportMachineEventRequest request) {
        Machine machine = authenticator.authenticate(machineKey);
        return MachineEventResponse.from(
                eventRepository.save(MachineEvent.record(machine.getId(), request.type(), request.message())));
    }
}
