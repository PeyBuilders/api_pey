package com.pey.api.features.machines.infrastructure.adapters;

import com.pey.api.features.machines.domain.entities.MachineEvent;

public final class MachineEventMapper {

    private MachineEventMapper() {
    }

    public static MachineEventJpaEntity toEntity(MachineEvent event) {
        MachineEventJpaEntity entity = new MachineEventJpaEntity();
        entity.setId(event.getId());
        entity.setMachineId(event.getMachineId());
        entity.setType(event.getType());
        entity.setMessage(event.getMessage());
        entity.setCreatedAt(event.getCreatedAt());
        return entity;
    }

    public static MachineEvent toDomain(MachineEventJpaEntity entity) {
        return MachineEvent.builder()
                .id(entity.getId())
                .machineId(entity.getMachineId())
                .type(entity.getType())
                .message(entity.getMessage())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
