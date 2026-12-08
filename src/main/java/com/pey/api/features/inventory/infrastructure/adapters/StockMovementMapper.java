package com.pey.api.features.inventory.infrastructure.adapters;

import com.pey.api.features.inventory.domain.entities.StockMovement;

public final class StockMovementMapper {

    private StockMovementMapper() {
    }

    public static StockMovementJpaEntity toEntity(StockMovement movement) {
        StockMovementJpaEntity entity = new StockMovementJpaEntity();
        entity.setId(movement.getId());
        entity.setLaneId(movement.getLaneId());
        entity.setType(movement.getType());
        entity.setQuantityDelta(movement.getQuantityDelta());
        entity.setReason(movement.getReason());
        entity.setCreatedAt(movement.getCreatedAt());
        return entity;
    }

    public static StockMovement toDomain(StockMovementJpaEntity entity) {
        return StockMovement.builder()
                .id(entity.getId())
                .laneId(entity.getLaneId())
                .type(entity.getType())
                .quantityDelta(entity.getQuantityDelta())
                .reason(entity.getReason())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
