package com.pey.api.features.machines.infrastructure.adapters;

import com.pey.api.features.machines.domain.entities.Machine;

public final class MachineMapper {

    private MachineMapper() {
    }

    public static MachineJpaEntity toEntity(Machine machine) {
        MachineJpaEntity entity = new MachineJpaEntity();
        entity.setId(machine.getId());
        entity.setUserId(machine.getUserId());
        entity.setName(machine.getName());
        entity.setLocationName(machine.getLocationName());
        entity.setLatitude(machine.getLatitude());
        entity.setLongitude(machine.getLongitude());
        entity.setApiKeyHash(machine.getApiKeyHash());
        entity.setActive(machine.isActive());
        entity.setCreatedAt(machine.getCreatedAt());
        return entity;
    }

    public static Machine toDomain(MachineJpaEntity entity) {
        return Machine.builder()
                .id(entity.getId())
                .userId(entity.getUserId())
                .name(entity.getName())
                .locationName(entity.getLocationName())
                .latitude(entity.getLatitude())
                .longitude(entity.getLongitude())
                .apiKeyHash(entity.getApiKeyHash())
                .active(entity.isActive())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
