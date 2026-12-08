package com.pey.api.features.machines.infrastructure.adapters;

import com.pey.api.features.machines.domain.entities.MachineStatus;

public final class MachineStatusMapper {

    private MachineStatusMapper() {
    }

    public static MachineStatusJpaEntity toEntity(MachineStatus status) {
        MachineStatusJpaEntity entity = new MachineStatusJpaEntity();
        entity.setMachineId(status.getMachineId());
        entity.setFirmwareVersion(status.getFirmwareVersion());
        entity.setLastSeenAt(status.getLastSeenAt());
        return entity;
    }

    public static MachineStatus toDomain(MachineStatusJpaEntity entity) {
        return MachineStatus.builder()
                .machineId(entity.getMachineId())
                .firmwareVersion(entity.getFirmwareVersion())
                .lastSeenAt(entity.getLastSeenAt())
                .build();
    }
}
