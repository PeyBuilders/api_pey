package com.pey.api.features.dashboard.application.usecases;

import com.pey.api.features.dashboard.application.dto.response.DashboardMachineResponse;
import com.pey.api.features.dashboard.domain.entities.MachineRole;
import com.pey.api.features.dashboard.domain.repositories.MachineViewerRepository;
import com.pey.api.features.machines.domain.repositories.MachineRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

@RequiredArgsConstructor
public class GetDashboardMachines {

    private final MachineRepository machineRepository;
    private final MachineViewerRepository viewerRepository;

    public List<DashboardMachineResponse> execute(Long userId) {
        Stream<DashboardMachineResponse> owned = machineRepository.findByUserId(userId).stream()
                .map(machine -> DashboardMachineResponse.from(machine, MachineRole.OWNER));
        Stream<DashboardMachineResponse> viewed = viewerRepository.findMachineIdsByUserId(userId).stream()
                .map(machineRepository::findById)
                .flatMap(Optional::stream)
                .map(machine -> DashboardMachineResponse.from(machine, MachineRole.VIEWER));
        return Stream.concat(owned, viewed).toList();
    }
}
