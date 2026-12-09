package com.pey.api.features.dashboard.application.dto.response;

import com.pey.api.features.dashboard.domain.entities.MachineRole;
import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.machines.domain.entities.MachineStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record DashboardMachineResponse(Long id, String name, String locationName, boolean active, MachineRole role,
                                       BigDecimal latitude, BigDecimal longitude, boolean online) {

    public static DashboardMachineResponse from(Machine machine, MachineRole role, MachineStatus status,
                                                LocalDateTime now) {
        return new DashboardMachineResponse(machine.getId(), machine.getName(), machine.getLocationName(),
                machine.isActive(), role, machine.getLatitude(), machine.getLongitude(), status.isOnline(now));
    }
}
