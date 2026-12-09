package com.pey.api.features.machines.application.dto.response;

import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.machines.domain.entities.MachineStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MachineResponse(Long id, String name, String locationName, BigDecimal latitude,
                              BigDecimal longitude, boolean active, boolean online,
                              String firmwareVersion, LocalDateTime lastSeenAt, LocalDateTime createdAt) {
    public static MachineResponse from(Machine machine, MachineStatus status, LocalDateTime now) {
        return new MachineResponse(machine.getId(), machine.getName(), machine.getLocationName(),
                machine.getLatitude(), machine.getLongitude(), machine.isActive(),
                status.isOnline(now), status.getFirmwareVersion(), status.getLastSeenAt(), machine.getCreatedAt());
    }
}
