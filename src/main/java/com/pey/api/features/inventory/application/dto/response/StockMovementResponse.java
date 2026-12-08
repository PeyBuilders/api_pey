package com.pey.api.features.inventory.application.dto.response;

import com.pey.api.features.inventory.domain.entities.MovementType;
import com.pey.api.features.inventory.domain.entities.StockMovement;

import java.time.LocalDateTime;

public record StockMovementResponse(Long id, Long laneId, MovementType type, int quantityDelta, String reason,
                                    LocalDateTime createdAt) {
    public static StockMovementResponse from(StockMovement movement) {
        return new StockMovementResponse(movement.getId(), movement.getLaneId(), movement.getType(),
                movement.getQuantityDelta(), movement.getReason(), movement.getCreatedAt());
    }
}
