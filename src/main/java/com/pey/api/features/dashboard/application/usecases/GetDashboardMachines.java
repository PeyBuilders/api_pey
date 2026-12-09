package com.pey.api.features.dashboard.application.usecases;

import com.pey.api.features.dashboard.application.dto.response.DashboardMachineResponse;
import com.pey.api.features.dashboard.domain.entities.MachineRole;
import com.pey.api.features.dashboard.domain.repositories.MachineViewerRepository;
import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.machines.domain.entities.MachineStatus;
import com.pey.api.features.machines.domain.repositories.MachineRepository;
import com.pey.api.features.machines.domain.repositories.MachineStatusRepository;
import lombok.RequiredArgsConstructor;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@RequiredArgsConstructor
public class GetDashboardMachines {

    private final MachineRepository machineRepository;
    private final MachineViewerRepository viewerRepository;
    private final MachineStatusRepository statusRepository;
    private final Clock clock;

    public List<DashboardMachineResponse> execute(Long userId) {
        List<Machine> owned = machineRepository.findByUserId(userId);
        List<Machine> viewed = viewerRepository.findMachineIdsByUserId(userId).stream()
                .map(machineRepository::findById)
                .flatMap(Optional::stream)
                .toList();
        Map<Long, MachineStatus> statuses = statusRepository
                .findByMachineIds(Stream.concat(owned.stream(), viewed.stream()).map(Machine::getId).toList())
                .stream()
                .collect(Collectors.toMap(MachineStatus::getMachineId, Function.identity()));
        LocalDateTime now = LocalDateTime.now(clock);
        return Stream.concat(
                        owned.stream().map(machine -> respond(machine, MachineRole.OWNER, statuses, now)),
                        viewed.stream().map(machine -> respond(machine, MachineRole.VIEWER, statuses, now)))
                .toList();
    }

    private DashboardMachineResponse respond(Machine machine, MachineRole role, Map<Long, MachineStatus> statuses,
                                             LocalDateTime now) {
        MachineStatus status = statuses.getOrDefault(machine.getId(), MachineStatus.unknown(machine.getId()));
        return DashboardMachineResponse.from(machine, role, status, now);
    }
}
