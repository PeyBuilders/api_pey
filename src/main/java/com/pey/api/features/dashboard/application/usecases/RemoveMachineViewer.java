package com.pey.api.features.dashboard.application.usecases;

import com.pey.api.features.dashboard.application.services.MachineAccess;
import com.pey.api.features.dashboard.domain.repositories.MachineViewerRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class RemoveMachineViewer {

    private final MachineAccess machineAccess;
    private final MachineViewerRepository viewerRepository;

    public void execute(Long userId, Long machineId, Long viewerUserId) {
        machineAccess.ensureOwner(userId, machineId);
        viewerRepository.delete(machineId, viewerUserId);
    }
}
