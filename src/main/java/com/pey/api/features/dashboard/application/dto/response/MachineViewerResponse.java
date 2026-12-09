package com.pey.api.features.dashboard.application.dto.response;

import com.pey.api.features.dashboard.domain.entities.MachineViewer;
import com.pey.api.features.users.domain.entities.User;

import java.time.LocalDateTime;

public record MachineViewerResponse(Long userId, String email, LocalDateTime createdAt) {
    public static MachineViewerResponse from(MachineViewer viewer, User user) {
        return new MachineViewerResponse(viewer.getUserId(), user.getEmail(), viewer.getCreatedAt());
    }
}
