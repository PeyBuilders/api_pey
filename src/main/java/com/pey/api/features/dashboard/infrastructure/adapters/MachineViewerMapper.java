package com.pey.api.features.dashboard.infrastructure.adapters;

import com.pey.api.features.dashboard.domain.entities.MachineViewer;

public final class MachineViewerMapper {

    private MachineViewerMapper() {
    }

    public static MachineViewerJpaEntity toEntity(MachineViewer viewer) {
        MachineViewerJpaEntity entity = new MachineViewerJpaEntity();
        entity.setMachineId(viewer.getMachineId());
        entity.setUserId(viewer.getUserId());
        entity.setCreatedAt(viewer.getCreatedAt());
        return entity;
    }

    public static MachineViewer toDomain(MachineViewerJpaEntity entity) {
        return MachineViewer.builder()
                .machineId(entity.getMachineId())
                .userId(entity.getUserId())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
