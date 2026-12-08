package com.pey.api.features.machines.application.services;

import com.pey.api.features.machines.application.dto.response.MachineResponse;
import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.machines.domain.entities.MachineStatus;
import com.pey.api.features.machines.domain.repositories.MachineStatusRepository;
import lombok.RequiredArgsConstructor;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class MachineResponder {

    private final MachineStatusRepository statusRepository;
    private final Clock clock;

    public MachineResponse one(Machine machine) {
        MachineStatus status = statusRepository.findByMachineId(machine.getId())
                .orElseGet(() -> MachineStatus.unknown(machine.getId()));
        return MachineResponse.from(machine, status, LocalDateTime.now(clock));
    }

    public List<MachineResponse> all(List<Machine> machines) {
        Map<Long, MachineStatus> statuses = statusRepository
                .findByMachineIds(machines.stream().map(Machine::getId).toList()).stream()
                .collect(Collectors.toMap(MachineStatus::getMachineId, Function.identity()));
        LocalDateTime now = LocalDateTime.now(clock);
        return machines.stream()
                .map(m -> MachineResponse.from(m, statuses.getOrDefault(m.getId(), MachineStatus.unknown(m.getId())), now))
                .toList();
    }
}
