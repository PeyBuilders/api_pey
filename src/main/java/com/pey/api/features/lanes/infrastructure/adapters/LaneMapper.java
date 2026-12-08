package com.pey.api.features.lanes.infrastructure.adapters;

import com.pey.api.features.lanes.domain.entities.Lane;

public final class LaneMapper {

    private LaneMapper() {
    }

    public static LaneJpaEntity toEntity(Lane lane) {
        LaneJpaEntity entity = new LaneJpaEntity();
        entity.setId(lane.getId());
        entity.setMachineId(lane.getMachineId());
        entity.setLaneNumber(lane.getLaneNumber());
        entity.setProductId(lane.getProductId());
        entity.setPrice(lane.getPrice());
        entity.setCapacity(lane.getCapacity());
        entity.setLowStockThreshold(lane.getLowStockThreshold());
        entity.setEnabled(lane.isEnabled());
        entity.setCreatedAt(lane.getCreatedAt());
        return entity;
    }

    public static Lane toDomain(LaneJpaEntity entity) {
        return Lane.builder()
                .id(entity.getId())
                .machineId(entity.getMachineId())
                .laneNumber(entity.getLaneNumber())
                .productId(entity.getProductId())
                .price(entity.getPrice())
                .capacity(entity.getCapacity())
                .lowStockThreshold(entity.getLowStockThreshold())
                .enabled(entity.isEnabled())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
