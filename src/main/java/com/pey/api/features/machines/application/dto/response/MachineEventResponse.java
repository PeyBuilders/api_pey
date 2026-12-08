package com.pey.api.features.machines.application.dto.response;

import com.pey.api.features.machines.domain.entities.MachineEvent;
import com.pey.api.features.machines.domain.entities.MachineEventType;

import java.time.LocalDateTime;

public record MachineEventResponse(Long id, MachineEventType type, String message, LocalDateTime createdAt) {
    public static MachineEventResponse from(MachineEvent event) {
        return new MachineEventResponse(event.getId(), event.getType(), event.getMessage(), event.getCreatedAt());
    }
}
