package com.pey.api.features.dashboard.domain.entities;

import com.pey.api.features.dashboard.domain.exceptions.InvalidViewerException;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class MachineViewer {

    private Long machineId;
    private Long userId;
    private LocalDateTime createdAt;

    public static MachineViewer grant(Long machineId, Long ownerId, Long viewerUserId) {
        if (ownerId.equals(viewerUserId)) {
            throw new InvalidViewerException("Ya eres el dueño de esta máquina");
        }
        return MachineViewer.builder()
                .machineId(machineId)
                .userId(viewerUserId)
                .build();
    }
}
