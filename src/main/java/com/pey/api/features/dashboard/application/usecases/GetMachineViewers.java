package com.pey.api.features.dashboard.application.usecases;

import com.pey.api.features.dashboard.application.dto.response.MachineViewerResponse;
import com.pey.api.features.dashboard.application.services.MachineAccess;
import com.pey.api.features.dashboard.domain.repositories.MachineViewerRepository;
import com.pey.api.features.users.domain.repositories.UserRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class GetMachineViewers {

    private final MachineAccess machineAccess;
    private final MachineViewerRepository viewerRepository;
    private final UserRepository userRepository;

    public List<MachineViewerResponse> execute(Long userId, Long machineId) {
        machineAccess.ensureOwner(userId, machineId);
        return viewerRepository.findByMachineId(machineId).stream()
                .flatMap(viewer -> userRepository.findById(viewer.getUserId()).stream()
                        .map(user -> MachineViewerResponse.from(viewer, user)))
                .toList();
    }
}
