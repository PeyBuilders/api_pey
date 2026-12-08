package com.pey.api.features.machines.application.usecases;

import com.pey.api.features.machines.application.dto.response.MachineEventResponse;
import com.pey.api.features.machines.application.services.OwnedMachineFinder;
import com.pey.api.features.machines.domain.repositories.MachineEventRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class GetMachineEvents {

    private static final int LIMIT = 50;

    private final OwnedMachineFinder finder;
    private final MachineEventRepository eventRepository;

    public List<MachineEventResponse> execute(Long userId, Long machineId) {
        finder.find(userId, machineId);
        return eventRepository.findLatest(machineId, LIMIT).stream().map(MachineEventResponse::from).toList();
    }
}
