package com.pey.api.features.dashboard.application.usecases;

import com.pey.api.features.dashboard.application.dto.request.AddMachineViewerRequest;
import com.pey.api.features.dashboard.application.dto.response.MachineViewerResponse;
import com.pey.api.features.dashboard.application.services.MachineAccess;
import com.pey.api.features.dashboard.domain.entities.MachineViewer;
import com.pey.api.features.dashboard.domain.exceptions.ViewerAlreadyAddedException;
import com.pey.api.features.dashboard.domain.exceptions.ViewerUserNotFoundException;
import com.pey.api.features.dashboard.domain.repositories.MachineViewerRepository;
import com.pey.api.features.users.domain.entities.User;
import com.pey.api.features.users.domain.repositories.UserRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class AddMachineViewer {

    private final MachineAccess machineAccess;
    private final MachineViewerRepository viewerRepository;
    private final UserRepository userRepository;

    public MachineViewerResponse execute(Long userId, Long machineId, AddMachineViewerRequest request) {
        machineAccess.ensureOwner(userId, machineId);
        User user = userRepository.findByEmail(request.email().trim().toLowerCase())
                .orElseThrow(ViewerUserNotFoundException::new);
        if (viewerRepository.exists(machineId, user.getId())) {
            throw new ViewerAlreadyAddedException();
        }
        MachineViewer viewer = viewerRepository.save(MachineViewer.grant(machineId, userId, user.getId()));
        return MachineViewerResponse.from(viewer, user);
    }
}
