package com.pey.api.features.dashboard.application.dto.response;

import com.pey.api.features.dashboard.domain.entities.MachineRole;
import com.pey.api.features.machines.domain.entities.Machine;

public record DashboardMachineResponse(Long id, String name, String locationName, boolean active, MachineRole role) {
    public static DashboardMachineResponse from(Machine machine, MachineRole role) {
        return new DashboardMachineResponse(machine.getId(), machine.getName(), machine.getLocationName(),
                machine.isActive(), role);
    }
}
