package com.pey.api.features.machines.domain.entities;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class MachineEvent {

    private Long id;
    private Long machineId;
    private MachineEventType type;
    private String message;
    private LocalDateTime createdAt;

    public static MachineEvent record(Long machineId, MachineEventType type, String message) {
        return MachineEvent.builder()
                .machineId(machineId)
                .type(type)
                .message(message == null || message.isBlank() ? null : message.trim())
                .build();
    }
}
